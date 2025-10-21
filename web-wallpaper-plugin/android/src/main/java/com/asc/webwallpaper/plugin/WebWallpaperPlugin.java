package com.asc.webwallpaper.plugin;

import android.content.Intent;
import android.util.Log;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "WebWallpaperPlugin")
public class WebWallpaperPlugin extends Plugin {

    private static final String TAG = "WebWallpaperPlugin";

    @PluginMethod
    public void echo(PluginCall call) {
        String value = call.getString("value");
        
        Log.d(TAG, "Echo called with: " + value);
        
        call.resolve(
            new com.getcapacitor.JSObject().put("value", value)
        );
    }

    @PluginMethod
    public void setWebWallpaper(PluginCall call) {
        Log.d(TAG, "setWebWallpaper called");
        
        String url = call.getString("url");
        Log.d(TAG, "URL received: " + url);
        
        if (url == null || (!url.startsWith("http://") && !url.startsWith("https://"))) {
            Log.e(TAG, "Invalid URL: " + url);
            call.reject("Invalid URL");
            return;
        }
        
        try {
            Intent intent = new Intent(getActivity().getApplicationContext(), WebWallpaperService.class);
            intent.setAction(WebWallpaperService.ACTION_SET_URL);
            intent.putExtra(WebWallpaperService.EXTRA_URL, url);
            getActivity().getApplicationContext().startService(intent);
            
            Log.d(TAG, "Service started successfully");
            // WICHTIG: Das war vermutlich das Problem!
            call.resolve();
            
        } catch (Exception e) {
            Log.e(TAG, "Error starting wallpaper service", e);
            call.reject("Error starting wallpaper service: " + e.getMessage());
        }
    }

    @PluginMethod
    public void setTouchEventsEnabled(PluginCall call) {
        boolean enabled = call.getBoolean("enabled", true);
        Log.d(TAG, "Setting touch events enabled: " + enabled);
        
        try {
            Intent intent = new Intent(getActivity().getApplicationContext(), WebWallpaperService.class);
            intent.setAction("SET_TOUCH_EVENTS");
            intent.putExtra("enabled", enabled);
            getActivity().getApplicationContext().startService(intent);
            
            call.resolve();
        } catch (Exception e) {
            Log.e(TAG, "Error setting touch events", e);
            call.reject("Error setting touch events: " + e.getMessage());
        }
    }
}
