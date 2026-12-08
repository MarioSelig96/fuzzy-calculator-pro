// Offline-Cache: App funktioniert nach dem ersten Öffnen auch ohne Netz.
const CACHE = 'fuzzycalc-v88';
const FILES = ['./', './index.html', './manifest.json', './icon-192.png?v=4', './icon-512.png?v=4', './logo.png?v=4', './optimal.png', './params.png', './scale.png', './btn-incdec.jpg?v=4', './btn-optimize.jpg?v=4', './settings.png?v=1', './theme-1.jpg?v=1', './theme-2.jpg?v=1', './theme-3.jpg?v=1', './theme-4.jpg?v=1', './theme-5.jpg?v=1', './theme-6.jpg?v=1', './theme-7.jpg?v=1', './theme-8.jpg?v=1', './theme-9.jpg?v=1', './theme-10.jpg?v=1', './theme-11.jpg?v=1', './theme-12.jpg?v=1', './theme-13.jpg?v=1'];

self.addEventListener('install', e => {
  e.waitUntil(caches.open(CACHE).then(c => c.addAll(FILES)).then(() => self.skipWaiting()));
});

self.addEventListener('activate', e => {
  e.waitUntil(
    caches.keys()
      .then(keys => Promise.all(keys.filter(k => k !== CACHE).map(k => caches.delete(k))))
      .then(() => self.clients.claim())
  );
});

// Netz zuerst (damit Updates ankommen), sonst Cache
self.addEventListener('fetch', e => {
  if (e.request.method !== 'GET' || new URL(e.request.url).pathname.startsWith('/api/')) return;   // API nie cachen
  e.respondWith(
    fetch(e.request)
      .then(res => { const copy = res.clone(); caches.open(CACHE).then(c => c.put(e.request, copy)); return res; })
      .catch(() => caches.match(e.request).then(r => r || caches.match('./index.html')))
  );
});
