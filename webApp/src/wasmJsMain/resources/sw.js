/*
 * Caching service worker. GitHub Pages sends `Cache-Control: max-age=600`, so without this every
 * visit more than 10 minutes after the last one revalidates the multi-MB .wasm files.
 *
 * - Content-hashed webpack .wasm modules never change: cache-first. index.html posts the current
 *   list after each load and older hashes are pruned.
 * - composeResources (font, images, seed DB) aren't hashed: stale-while-revalidate, so a changed
 *   resource shows up one load after a deploy.
 * - Everything else (index.html, merrPatenten.js, sqlite3.*) goes straight to the network.
 *
 * It replaces coi-serviceworker.js: registering it at the same scope takes over that registration.
 */
const CACHE_NAME = "merrpatenten-v1";
const HASHED_WASM = /\/[0-9a-f]{20}\.wasm$/;
const COMPOSE_RESOURCES = /\/composeResources\//;

self.addEventListener("install", () => self.skipWaiting());
self.addEventListener("activate", (event) => event.waitUntil(self.clients.claim()));

self.addEventListener("fetch", (event) => {
    const request = event.request;
    if (request.method !== "GET" || request.headers.has("range")) return;
    const url = new URL(request.url);
    if (url.origin !== self.location.origin) return;

    if (HASHED_WASM.test(url.pathname)) {
        event.respondWith(cacheFirst(request));
    } else if (COMPOSE_RESOURCES.test(url.pathname)) {
        event.respondWith(staleWhileRevalidate(event, request));
    }
});

async function cacheFirst(request) {
    const cache = await caches.open(CACHE_NAME);
    const cached = await cache.match(request);
    if (cached) return cached;
    const response = await fetch(request);
    if (response.ok) await cache.put(request, response.clone());
    return response;
}

async function staleWhileRevalidate(event, request) {
    const cache = await caches.open(CACHE_NAME);
    const cached = await cache.match(request);
    const network = fetch(request).then(async (response) => {
        if (response.ok) await cache.put(request, response.clone());
        return response;
    });
    if (cached) {
        event.waitUntil(network.catch(() => {}));
        return cached;
    }
    return network;
}

// From index.html: { type: "wasm-modules", urls: [...] } — the hashed modules of the current build.
// Caches any that are missing (the first visit isn't controlled yet) and drops stale ones.
self.addEventListener("message", (event) => {
    const data = event.data;
    if (!data || data.type !== "wasm-modules" || !Array.isArray(data.urls)) return;
    const current = new Set(data.urls.map((u) => new URL(u, self.registration.scope).href));
    event.waitUntil((async () => {
        const cache = await caches.open(CACHE_NAME);
        const keys = await cache.keys();
        const cachedUrls = new Set(keys.map((r) => r.url));
        await Promise.all(keys
            .filter((r) => HASHED_WASM.test(new URL(r.url).pathname) && !current.has(r.url))
            .map((r) => cache.delete(r)));
        await Promise.all([...current]
            .filter((u) => !cachedUrls.has(u))
            .map((u) => cache.add(u).catch(() => {})));
    })());
});
