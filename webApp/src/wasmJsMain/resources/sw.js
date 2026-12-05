/*
 * Caching service worker. GitHub Pages sends `Cache-Control: max-age=600`, so without this every
 * visit more than 10 minutes after the last one revalidates the multi-MB .wasm files.
 *
 * - Content-hashed webpack .wasm modules never change: cache-first. index.html posts the current
 *   list after each load and older hashes are pruned.
 * - composeResources (font, images, seed DB) aren't hashed: stale-while-revalidate, so a changed
 *   resource shows up one load after a deploy.
 * - Everything else (index.html, merrPatenten.js, sqlite3.*, and Compose .cvr string tables, which
 *   are byte-offset-indexed by the compiled .wasm) goes straight to the network.
 *
 * It replaces coi-serviceworker.js: registering it at the same scope takes over that registration.
 */
const CACHE_NAME = "merrpatenten-v1";
const HASHED_WASM = /\/[0-9a-f]{20}\.wasm$/;
const COMPOSE_RESOURCES = /\/composeResources\//;
const CVR_RESOURCE = /\.cvr$/;

self.addEventListener("install", () => self.skipWaiting());
self.addEventListener("activate", (event) => {
    event.waitUntil((async () => {
        const cache = await openCache();
        if (cache) {
            try {
                const keys = await cache.keys();
                await Promise.all(keys
                    .filter((r) => CVR_RESOURCE.test(new URL(r.url).pathname))
                    .map((r) => cache.delete(r)));
            } catch (_) {}
        }
        await self.clients.claim();
    })());
});

self.addEventListener("fetch", (event) => {
    const request = event.request;
    if (request.method !== "GET" || request.headers.has("range")) return;
    const url = new URL(request.url);
    if (url.origin !== self.location.origin) return;

    if (HASHED_WASM.test(url.pathname)) {
        event.respondWith(cacheFirst(request));
    } else if (COMPOSE_RESOURCES.test(url.pathname) && !CVR_RESOURCE.test(url.pathname)) {
        event.respondWith(staleWhileRevalidate(event, request));
    }
});

async function openCache() {
    try {
        return await caches.open(CACHE_NAME);
    } catch (_) {
        return null;
    }
}

async function cachePutSafe(cache, request, response) {
    if (!cache || !response.ok) return;
    try {
        await cache.put(request, response.clone());
    } catch (_) {
        // Ignore quota/storage errors so a successful network fetch still resolves.
    }
}

async function cacheFirst(request) {
    const cache = await openCache();
    if (cache) {
        try {
            const cached = await cache.match(request);
            if (cached) return cached;
        } catch (_) {}
    }
    const response = await fetch(request);
    await cachePutSafe(cache, request, response);
    return response;
}

async function staleWhileRevalidate(event, request) {
    const cache = await openCache();
    let cached;
    if (cache) {
        try {
            cached = await cache.match(request);
        } catch (_) {}
    }
    const network = fetch(request).then(async (response) => {
        await cachePutSafe(cache, request, response);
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
        const cache = await openCache();
        if (!cache) return;
        const keys = await cache.keys();
        const cachedUrls = new Set(keys.map((r) => r.url));
        await Promise.all(keys
            .filter((r) => HASHED_WASM.test(new URL(r.url).pathname) && !current.has(r.url))
            .map((r) => cache.delete(r)));
        await Promise.all([...current]
            .filter((u) => !cachedUrls.has(u))
            .map((u) => cache.add(u).catch(() => {})));
    })().catch(() => {}));
});
