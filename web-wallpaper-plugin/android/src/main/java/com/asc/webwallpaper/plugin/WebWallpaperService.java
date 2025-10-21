package com.asc.webwallpaper.plugin;

import android.service.wallpaper.WallpaperService;
import android.content.Intent;
import android.view.SurfaceHolder;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebSettings;
import android.webkit.JavascriptInterface;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Bitmap;
import android.content.Context;
import android.util.Log;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.MotionEvent;
import android.widget.FrameLayout;

public class WebWallpaperService extends WallpaperService {
    private static final String TAG = "WebWallpaperService";
    public static final String ACTION_SET_URL = "com.asc.webwallpaper.plugin.SET_URL";
    public static final String EXTRA_URL = "extra_url";
    private static boolean touchEventsEnabled = true;
    
    private static String currentUrl = "https://billard-asc46.de";

    @Override
    public Engine onCreateEngine() {
        return new WebEngine();
    }

    // Separate Klasse für das JavaScript-Interface
    public class WallpaperJavaScriptInterface {
        private WebEngine engine;
        
        public WallpaperJavaScriptInterface(WebEngine engine) {
            this.engine = engine;
        }
        
        @JavascriptInterface
        public void requestRedraw() {
            Log.d(TAG, "JavaScript requested redraw");
            if (engine != null) {
                engine.setNeedsRedraw(true);
            }
        }
        
        @JavascriptInterface
        public void onSliderChange() {
            Log.d(TAG, "Slider change detected");
            if (engine != null) {
                engine.setNeedsRedraw(true);
                engine.updateLastTouchTime();
            }
        }
        
        @JavascriptInterface
        public void onAnimationStart() {
            Log.d(TAG, "Animation started");
            if (engine != null) {
                engine.setNeedsRedraw(true);
                engine.updateLastTouchTime();
            }
        }
    }

    private class WebEngine extends Engine {
        private WebView webView;
        private Handler mainHandler;
        private boolean isVisible = false;
        private boolean isDestroyed = false;
        private Runnable drawRunnable;
        private FrameLayout container;
        private int width = 1080;
        private int height = 2400;
        private int originalWidth = 0;
        private int originalHeight = 0;
        private boolean isInitialized = false;
        
        // Performance-Optimierung
        private boolean needsRedraw = true;
        private long lastDrawTime = 0;
        private long lastTouchTime = 0;
        private static final long MIN_DRAW_INTERVAL = 16; // 60 FPS max
        private static final long IDLE_DRAW_INTERVAL = 100; // 10 FPS bei Inaktivität
        private static final long ACTIVE_PERIOD = 5000; // 5 Sekunden nach Touch als "aktiv"

        @Override
        public void onCreate(SurfaceHolder surfaceHolder) {
            super.onCreate(surfaceHolder);
            mainHandler = new Handler(Looper.getMainLooper());
            
            // Touch-Events aktivieren
            setTouchEventsEnabled(touchEventsEnabled);
            
            Log.d(TAG, "Engine created with optimized touch and animation support");
            
            drawRunnable = new Runnable() {
                @Override
                public void run() {
                    if (isVisible && !isDestroyed && webView != null) {
                        long currentTime = System.currentTimeMillis();
                        boolean isActive = (currentTime - lastTouchTime) < ACTIVE_PERIOD;
                        
                        if (needsRedraw || isActive || shouldDrawForAnimation()) {
                            drawWebViewToCanvas();
                            needsRedraw = false;
                            lastDrawTime = currentTime;
                        }
                        
                        // Dynamisches Intervall: schneller bei Aktivität, langsamer bei Ruhe
                        long nextDelay = isActive ? MIN_DRAW_INTERVAL : IDLE_DRAW_INTERVAL;
                        mainHandler.postDelayed(this, nextDelay);
                    }
                }
            };
        }

        @Override
        public void onSurfaceCreated(SurfaceHolder holder) {
            super.onSurfaceCreated(holder);
            Log.d(TAG, "Surface created");
            
            mainHandler.post(() -> {
                createWebView();
                loadUrl(currentUrl);
            });
        }

        @Override
        public void onSurfaceChanged(SurfaceHolder holder, int format, int width, int height) {
            super.onSurfaceChanged(holder, format, width, height);
            Log.d(TAG, "Surface changed: " + width + "x" + height);
            
            // Nur beim ersten Mal oder bei Orientierungsänderung anpassen
            if (!isInitialized || isOrientationChange(width, height)) {
                this.width = width;
                this.height = height;
                
                if (!isInitialized) {
                    originalWidth = width;
                    originalHeight = height;
                    isInitialized = true;
                }
                
                if (webView != null) {
                    mainHandler.post(() -> {
                        resizeWebView();
                        needsRedraw = true;
                    });
                }
                
                Log.d(TAG, "WebView resized to: " + width + "x" + height);
            } else {
                Log.d(TAG, "Size change ignored (likely system UI): " + width + "x" + height);
            }
        }

        private boolean isOrientationChange(int newWidth, int newHeight) {
            if (!isInitialized) return true;
            
            // Prüfen ob es eine echte Orientierungsänderung ist
            // (Breite und Höhe tauschen sich um)
            boolean wasPortrait = originalHeight > originalWidth;
            boolean isPortrait = newHeight > newWidth;
            
            // Orientierung hat sich geändert
            if (wasPortrait != isPortrait) {
                originalWidth = newWidth;
                originalHeight = newHeight;
                return true;
            }
            
            // Oder signifikante Größenänderung (mehr als 20% Unterschied)
            double widthDiff = Math.abs(newWidth - originalWidth) / (double)originalWidth;
            double heightDiff = Math.abs(newHeight - originalHeight) / (double)originalHeight;
            
            if (widthDiff > 0.2 || heightDiff > 0.2) {
                originalWidth = newWidth;
                originalHeight = newHeight;
                return true;
            }
            
            return false;
        }

        @Override
        public void onVisibilityChanged(boolean visible) {
            super.onVisibilityChanged(visible);
            isVisible = visible;
            Log.d(TAG, "Visibility changed: " + visible);
            
            if (webView != null) {
                mainHandler.post(() -> {
                    if (visible) {
                        webView.onResume();
                        needsRedraw = true;
                        startDrawing();
                    } else {
                        webView.onPause();
                        stopDrawing();
                    }
                });
            }
        }

        @Override
        public void onSurfaceDestroyed(SurfaceHolder holder) {
            super.onSurfaceDestroyed(holder);
            Log.d(TAG, "Surface destroyed");
            isDestroyed = true;
            
            mainHandler.post(() -> {
                stopDrawing();
                if (webView != null) {
                    webView.destroy();
                    webView = null;
                }
                container = null;
            });
        }

        // Optimiertes Touch-Event-Handling
        @Override
        public void onTouchEvent(MotionEvent event) {
            if (!touchEventsEnabled) {
                Log.d(TAG, "Touch events disabled, ignoring touch");
                return; // Touch-Events ignorieren
            }
            super.onTouchEvent(event);
            
            if (webView != null && !isDestroyed) {
                lastTouchTime = System.currentTimeMillis();
                
                mainHandler.post(() -> {
                    try {
                        // Touch-Koordinaten loggen für Debugging
                        Log.d(TAG, "Touch event: " + event.getAction() + 
                              " at (" + event.getX() + ", " + event.getY() + ")");
                        
                        // Touch-Event an WebView weiterleiten
                        webView.dispatchTouchEvent(event);
                        
                        // Sofortiges Neuzeichnen nach Touch
                        needsRedraw = true;
                        drawWebViewToCanvas();
                        
                    } catch (Exception e) {
                        Log.e(TAG, "Error handling touch event", e);
                    }
                });
            }
        }

        private boolean shouldDrawForAnimation() {
            // Zeichne häufiger kurz nach dem Laden der Seite (für Slider-Initialisierung)
            return (System.currentTimeMillis() - lastDrawTime) < 2000;
        }

        // Öffentliche Methoden für das JavaScript-Interface
        public void setNeedsRedraw(boolean needsRedraw) {
            this.needsRedraw = needsRedraw;
        }
        
        public void updateLastTouchTime() {
            this.lastTouchTime = System.currentTimeMillis();
        }

        private void createWebView() {
            if (webView != null) return;
    
            Context context = getApplicationContext();
            
            // Container erstellen
            container = new FrameLayout(context);
            
            // WebView erstellen
            webView = new WebView(context);
            
            // WebView-Einstellungen für optimale Performance
            WebSettings settings = webView.getSettings();
            settings.setJavaScriptEnabled(true);
            settings.setDomStorageEnabled(true);
            settings.setLoadWithOverviewMode(true);
            settings.setUseWideViewPort(true);
            settings.setBuiltInZoomControls(false);
            settings.setDisplayZoomControls(false);
            settings.setSupportZoom(false);
            settings.setAllowFileAccess(true);
            settings.setAllowContentAccess(true);
            settings.setMediaPlaybackRequiresUserGesture(false);
            
            // Performance-Optimierungen für Animationen
            settings.setRenderPriority(WebSettings.RenderPriority.HIGH);
            settings.setCacheMode(WebSettings.LOAD_DEFAULT);
            
            // Touch-Events aktivieren
            webView.setFocusable(true);
            webView.setFocusableInTouchMode(true);
            webView.setClickable(true);
            
            // Hardware-Beschleunigung für flüssige Animationen
            webView.setLayerType(View.LAYER_TYPE_HARDWARE, null);
            
            // JavaScript-Interface hinzufügen (KORRIGIERT - kleines 's')
            webView.addJavascriptInterface(new WallpaperJavaScriptInterface(this), "WallpaperInterface");
            
            webView.setWebViewClient(new WebViewClient() {
                @Override
                public void onPageFinished(WebView view, String url) {
                    Log.d(TAG, "Page loaded: " + url);
                    
                    // JavaScript für automatische Animation-Erkennung injizieren
                    String animationJS = 
                        "if(typeof WallpaperInterface !== 'undefined') {" +
                        "  console.log('WallpaperInterface available');" +
                        "  " +
                        "  // Slider/Carousel-Erkennung" +
                        "  setInterval(function() { WallpaperInterface.requestRedraw(); }, 1000);" +
                        "  " +
                        "  // Animation-Event-Listener" +
                        "  document.addEventListener('animationstart', function(e) {" +
                        "    console.log('Animation started:', e.animationName);" +
                        "    WallpaperInterface.onAnimationStart();" +
                        "  });" +
                        "  " +
                        "  document.addEventListener('transitionstart', function(e) {" +
                        "    console.log('Transition started:', e.propertyName);" +
                        "    WallpaperInterface.onAnimationStart();" +
                        "  });" +
                        "  " +
                        "  // Slider-spezifische Events" +
                        "  document.addEventListener('click', function(e) {" +
                        "    if(e.target.closest('.slider, .carousel, .swiper')) {" +
                        "      WallpaperInterface.onSliderChange();" +
                        "    }" +
                        "  });" +
                        "}";
                    
                    view.evaluateJavascript(animationJS, result -> {
                        Log.d(TAG, "Animation detection JavaScript injected");
                    });
                    
                    needsRedraw = true;
                    mainHandler.postDelayed(() -> {
                        if (isVisible && !isDestroyed) {
                            startDrawing();
                        }
                    }, 1000);
                }
                
                @Override
                public void onPageStarted(WebView view, String url, Bitmap favicon) {
                    Log.d(TAG, "Page started loading: " + url);
                    needsRedraw = true;
                }
                
                @Override
                public boolean shouldOverrideUrlLoading(WebView view, String url) {
                    // Links in derselben WebView öffnen
                    Log.d(TAG, "Loading new URL: " + url);
                    needsRedraw = true;
                    return false;
                }
            });
            
            // WebView zum Container hinzufügen
            container.addView(webView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            ));
            
            resizeWebView();
            
            Log.d(TAG, "WebView created with animation and touch support");
        }

        private void resizeWebView() {
            if (webView == null) return;
            
            // WebView-Layout setzen
            ViewGroup.LayoutParams params = webView.getLayoutParams();
            if (params == null) {
                params = new FrameLayout.LayoutParams(width, height);
            } else {
                params.width = width;
                params.height = height;
            }
            webView.setLayoutParams(params);
            
            // WebView messen und layouten
            webView.measure(
                View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY)
            );
            webView.layout(0, 0, width, height);
            
            Log.d(TAG, "WebView resized to: " + width + "x" + height);
        }

        private void loadUrl(String url) {
            if (webView != null && url != null) {
                Log.d(TAG, "Loading URL: " + url);
                webView.loadUrl(url);
                needsRedraw = true;
            }
        }

        private void startDrawing() {
            if (isVisible && !isDestroyed && webView != null) {
                mainHandler.removeCallbacks(drawRunnable);
                mainHandler.post(drawRunnable);
            }
        }

        private void stopDrawing() {
            mainHandler.removeCallbacks(drawRunnable);
        }

        private void drawWebViewToCanvas() {
            if (!isVisible || isDestroyed || webView == null) return;
            
            SurfaceHolder holder = getSurfaceHolder();
            if (holder == null) return;
            
            Canvas canvas = null;
            try {
                canvas = holder.lockCanvas();
                if (canvas != null) {
                    // Canvas mit schwarzem Hintergrund füllen
                    canvas.drawColor(android.graphics.Color.BLACK);
                    
                    // WebView auf Canvas zeichnen
                    canvas.save();
                    webView.draw(canvas);
                    canvas.restore();
                }
            } catch (Exception e) {
                Log.e(TAG, "Error drawing WebView", e);
            } finally {
                if (canvas != null) {
                    try {
                        holder.unlockCanvasAndPost(canvas);
                    } catch (Exception e) {
                        Log.e(TAG, "Error unlocking canvas", e);
                    }
                }
            }
        }

        public void updateUrl(String url) {
            currentUrl = url;
            if (webView != null) {
                mainHandler.post(() -> loadUrl(url));
            }
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            String action = intent.getAction();
            
            if (ACTION_SET_URL.equals(action)) {
                String url = intent.getStringExtra(EXTRA_URL);
                if (url != null) {
                    Log.d(TAG, "Updating URL to: " + url);
                    currentUrl = url;
                }
            } else if ("SET_TOUCH_EVENTS".equals(action)) {
                touchEventsEnabled = intent.getBooleanExtra("enabled", true);
                Log.d(TAG, "Touch events enabled: " + touchEventsEnabled);
            }
        }
        return START_STICKY;
    }
}
