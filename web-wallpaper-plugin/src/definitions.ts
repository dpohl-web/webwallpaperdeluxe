export interface WebWallPaperPlugin {
  echo(options: { value: string }): Promise<{ value: string }>;
  setWebWallpaper(options: { url: string }): Promise<void>;
  setTouchEventsEnabled(options: { enabled: boolean }): Promise<void>;
}
