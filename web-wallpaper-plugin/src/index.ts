import { registerPlugin } from '@capacitor/core';

import type { WebWallPaperPlugin } from './definitions';

const WebWallPaper = registerPlugin<WebWallPaperPlugin>('WebWallPaper', {
  web: () => import('./web').then((m) => new m.WebWallPaperWeb()),
});

export * from './definitions';
export { WebWallPaper };
