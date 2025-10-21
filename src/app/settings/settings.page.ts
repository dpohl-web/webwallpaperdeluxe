import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { 
  IonContent, 
  IonHeader, 
  IonTitle, 
  IonToolbar, 
  IonItem, 
  IonToggle, 
  IonLabel,
  IonCard,
  IonCardHeader,
  IonCardTitle,
  IonCardContent,
  IonNote,
  IonButton,
  IonBackButton,
  IonButtons,
  ToastController
} from '@ionic/angular/standalone';

import { WallpaperSettingsService } from '../services/wallpaper-settings.service';
import { registerPlugin } from '@capacitor/core';
import type { WebWallPaperPlugin } from 'web-wallpaper-plugin';

const webWallpaperPlugin = registerPlugin<WebWallPaperPlugin>('WebWallpaperPlugin');

@Component({
  selector: 'app-settings',
  templateUrl: './settings.page.html',
  styleUrls: ['./settings.page.scss'],
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    IonContent,
    IonHeader,
    IonTitle,
    IonToolbar,
    IonItem,
    IonToggle,
    IonLabel,
    IonCard,
    IonCardHeader,
    IonCardTitle,
    IonCardContent,
    IonNote,
    IonButton,
    IonBackButton,
    IonButtons
  ]
})
export class SettingsPage implements OnInit {
  settings = {
    touchEventsEnabled: true,
    currentUrl: 'https://billard-asc46.de'
  };

  constructor(
    private settingsService: WallpaperSettingsService,
    private toastController: ToastController
  ) {}

  async ngOnInit() {
    this.settings = await this.settingsService.getSettings();
  }

  async onTouchEventsToggle(event: any) {
    this.settings.touchEventsEnabled = event.detail.checked;
    await this.settingsService.setTouchEventsEnabled(this.settings.touchEventsEnabled);
    
    try {
      await webWallpaperPlugin.setTouchEventsEnabled({ 
        enabled: this.settings.touchEventsEnabled 
      });
      
      const toast = await this.toastController.create({
        message: this.settings.touchEventsEnabled 
          ? 'Touch-Events aktiviert' 
          : 'Touch-Events deaktiviert',
        duration: 2000,
        color: 'success',
        position: 'top'
      });
      await toast.present();
      
    } catch (error) {
      console.error('Error updating touch events:', error);
    }
  }

  async resetSettings() {
    this.settings = {
      touchEventsEnabled: true,
      currentUrl: 'https://billard-asc46.de'
    };
    await this.settingsService.updateSettings(this.settings);
    
    try {
      await webWallpaperPlugin.setTouchEventsEnabled({ enabled: true });
    } catch (error) {
      console.error('Error resetting settings:', error);
    }
  }
}
