import { ComponentFixture, TestBed } from '@angular/core/testing';
import { WebWallpaperPage } from './web-wallpaper.page';

describe('WebWallpaperPage', () => {
  let component: WebWallpaperPage;
  let fixture: ComponentFixture<WebWallpaperPage>;

  beforeEach(() => {
    fixture = TestBed.createComponent(WebWallpaperPage);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
