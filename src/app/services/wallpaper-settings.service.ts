import { Injectable } from '@angular/core';
import { Preferences } from '@capacitor/preferences';

@Injectable({
  providedIn: 'root'
})
export class WallpaperSettingsService {
  private readonly SETTINGS_KEY = 'wallpaper_settings';
  
  private defaultSettings = {
    touchEventsEnabled: true,
    currentUrl: 'https://billard-asc46.de'
  };

  constructor() {}

  async getSettings() {
    const { value } = await Preferences.get({ key: this.SETTINGS_KEY });
    if (value) {
      return { ...this.defaultSettings, ...JSON.parse(value) };
    }
    return this.defaultSettings;
  }

  async updateSettings(settings: any) {
    await Preferences.set({ 
      key: this.SETTINGS_KEY, 
      value: JSON.stringify(settings) 
    });
  }

  async setTouchEventsEnabled(enabled: boolean) {
    const settings = await this.getSettings();
    settings.touchEventsEnabled = enabled;
    await this.updateSettings(settings);
  }

  async getTouchEventsEnabled(): Promise<boolean> {
    const settings = await this.getSettings();
    return settings.touchEventsEnabled;
  }
}
