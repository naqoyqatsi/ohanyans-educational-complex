/*
 * Keeps the app's own files for offline use. Calls to the school portal go
 * straight to the network: the page caches their responses itself, encrypted.
 *
 * Every file of the app is listed in FILES. A new version (version.js) makes
 * the browser install this worker again, which fetches them all afresh.
 */
importScripts('./version.js');

const CACHE = `app-${self.APP_VERSION}`;

const FILES = [
  './',
  'index.html',
  'version.js',
  'manifest.webmanifest',
  'css/app.css',
  'js/app.js',
  'js/context.js',
  'js/dates.js',
  'js/models.js',
  'js/repository.js',
  'js/storage.js',
  'js/strings.js',
  'js/subjects.js',
  'js/ui.js',
  'js/viewmodels.js',
  'js/screens/about.js',
  'js/screens/add.js',
  'js/screens/child.js',
  'js/screens/children.js',
  'js/screens/notifications.js',
  'js/screens/settings.js',
  'icons/icon.svg',
  'icons/icon-192.png',
  'icons/icon-512.png',
  'icons/maskable-512.png',
  'icons/apple-touch-icon.png',
];

self.addEventListener('install', (event) => {
  event.waitUntil(
    caches.open(CACHE)
      .then((cache) => cache.addAll(FILES.map((f) => new Request(f, { cache: 'reload' }))))
      .then(() => self.skipWaiting()),
  );
});

self.addEventListener('activate', (event) => {
  event.waitUntil(
    caches.keys()
      .then((keys) => Promise.all(keys.filter((k) => k.startsWith('app-') && k !== CACHE).map((k) => caches.delete(k))))
      .then(() => self.clients.claim()),
  );
});

self.addEventListener('fetch', (event) => {
  const { request } = event;
  const url = new URL(request.url);
  if (request.method !== 'GET' || url.origin !== self.location.origin) return;
  // The page itself, whatever its hash or query, is the cached index.
  const key = request.mode === 'navigate' ? './' : request;
  event.respondWith(
    caches.open(CACHE)
      .then((cache) => cache.match(key, { ignoreSearch: request.mode === 'navigate' }))
      .then((hit) => hit ?? fetch(request)),
  );
});
