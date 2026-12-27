// Uygulamanın internetsiz açılmasını sağlar. Dosyaları değiştirince sürüm numarasını artır.
const SURUM = "donem-takip-v3";
const DOSYALAR = ["./", "index.html", "manifest.webmanifest", "icon-192.png", "icon-512.png", "icon-180.png"];
self.addEventListener("install", e => e.waitUntil(caches.open(SURUM).then(c => c.addAll(DOSYALAR)).then(() => self.skipWaiting())));
self.addEventListener("activate", e => e.waitUntil(caches.keys().then(l => Promise.all(l.filter(k => k.startsWith("donem-takip-") && k !== SURUM).map(k => caches.delete(k)))).then(() => self.clients.claim())));
// Önce internetten dener, olmazsa kayıtlı kopyayı açar.
self.addEventListener("fetch", e => {
  if (e.request.method !== "GET") return;
  e.respondWith(fetch(e.request).then(r => {
    if (r.ok || r.type === "opaque") { const k = r.clone(); e.waitUntil(caches.open(SURUM).then(c => c.put(e.request, k))); }
    return r;
  }).catch(async () => (await caches.match(e.request)) || (e.request.mode === "navigate" ? caches.match("index.html") : Response.error())));
});
