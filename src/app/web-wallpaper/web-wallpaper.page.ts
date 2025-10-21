import { Component } from '@angular/core';
import {
  FormBuilder,
  FormGroup,
  FormsModule,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { registerPlugin } from '@capacitor/core';
import { IonicModule } from '@ionic/angular';
import { Router } from '@angular/router';
import type { WebWallPaperPlugin } from 'web-wallpaper-plugin';
import { CommonModule } from '@angular/common';
// Alle nötigen Ionic-Komponenten einzeln importieren
import {
  IonHeader,
  IonToolbar,
  IonTitle,
  IonContent,
  IonCard,
  IonCardHeader,
  IonCardTitle,
  IonCardSubtitle,
  IonCardContent,
  IonItem,
  IonLabel,
  IonInput,
  IonButton,
  IonText,
  IonNote,
} from '@ionic/angular/standalone';

// andere Variable (camelCase)
const webWallpaperPlugin =
  registerPlugin<WebWallPaperPlugin>('WebWallpaperPlugin');

@Component({
  selector: 'app-web-wallpaper',
  templateUrl: './web-wallpaper.page.html',
  styleUrls: ['./web-wallpaper.page.scss'],
  imports: [
    CommonModule,
    ReactiveFormsModule,
    IonHeader,
    IonToolbar,
    IonTitle,
    IonContent,
    IonCard,
    IonCardHeader,
    IonCardTitle,
    IonCardSubtitle,
    IonCardContent,
    IonItem,
    IonLabel,
    IonInput,
    IonButton,
    IonText,
    IonNote,
  ],
})
export class WebWallpaperPage {
  wallpaperForm: FormGroup;
  status: string = '';

  constructor(
    private fb: FormBuilder,
    private router: Router,
  ) {
    this.wallpaperForm = this.fb.group({
      url: ['', [Validators.required, Validators.pattern('https?://.+')]],
    });
  }

  goToSettings() {
    this.router.navigate(['/settings']);
  }

  async setWallpaper() {
    if (this.wallpaperForm.invalid) {
      this.status = 'Bitte gib eine gültige URL ein (http/https).';
      return;
    }
    const url = this.wallpaperForm.value.url;
    try {
      await webWallpaperPlugin.setWebWallpaper({ url });
      this.status = 'Wallpaper wurde gesetzt!';
    } catch (err: any) {
      this.status = 'Fehler: ' + (err?.message || err);
    }
  }

  get url() {
    return this.wallpaperForm.get('url');
  }
}
