import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: 'home',
    loadComponent: () => import('./home/home.page').then((m) => m.HomePage),
  },
  {
    path: 'web-wallpaper',
    loadComponent: () => import('./web-wallpaper/web-wallpaper.page').then( m => m.WebWallpaperPage)
  },
  {
    path: 'settings',
    loadComponent: () => import('./settings/settings.page').then((m) => m.SettingsPage),
  },
  {
    path: '',
    redirectTo: 'web-wallpaper',
    pathMatch: 'full',
  },
];
