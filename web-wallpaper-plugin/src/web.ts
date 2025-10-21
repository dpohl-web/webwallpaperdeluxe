import { WebPlugin } from '@capacitor/core';

import type { WebWallPaperPlugin } from './definitions';

export class WebWallPaperWeb extends WebPlugin implements WebWallPaperPlugin {
  async echo(options: { value: string }): Promise<{ value: string }> {
    console.log('ECHO', options);
    return options;
  }

  async setWebWallpaper(options: { url: string }): Promise<void> {
    console.log('setWebWallpaper called on web platform with URL:', options.url);
    // Web-Browser können keine Live-Wallpaper setzen, daher nur Logging
    // Alternativ: Fehlermeldung werfen oder Fallback-Verhalten implementieren
    throw new Error('setWebWallpaper is not supported on web platform. This feature requires a native Android app.');
  }

  async setTouchEventsEnabled(options: { enabled: boolean }): Promise<void> {
    console.log('setTouchEventsEnabled called on web platform with enabled:', options.enabled);
    // Web platform does not support touch events for wallpaper, so just log or ignore
    return;
  }
}

