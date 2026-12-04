/*! coi-serviceworker - enables COOP/COEP headers on static hosts like GitHub Pages for SharedArrayBuffer/OPFS */
if (typeof window === "undefined") {
  self.addEventListener("install", () => self.skipWaiting());
  self.addEventListener("activate", (event) => event.waitUntil(self.clients.claim()));

  self.addEventListener("fetch", (event) => {
    const request = event.request;
    if (request.cache === "only-if-cached" && request.mode !== "same-origin") {
      return;
    }

    event.respondWith(
      fetch(request)
        .then((response) => {
          if (response.status === 0) {
            return response;
          }

          const headers = new Headers(response.headers);
          headers.set("Cross-Origin-Embedder-Policy", "require-corp");
          headers.set("Cross-Origin-Opener-Policy", "same-origin");
          headers.set("Cross-Origin-Resource-Policy", "cross-origin");

          return new Response(response.body, {
            status: response.status,
            statusText: response.statusText,
            headers,
          });
        })
        .catch((err) => {
          console.error("[coi-serviceworker] fetch failed:", err);
          throw err;
        })
    );
  });
} else {
  (() => {
    if (window.crossOriginIsolated) {
      return;
    }
    if (!window.isSecureContext || !("serviceWorker" in navigator)) {
      return;
    }

    const reloadedKey = "coiReloadedBySelf";
    if (window.sessionStorage.getItem(reloadedKey)) {
      window.sessionStorage.removeItem(reloadedKey);
      return;
    }

    navigator.serviceWorker
      .register("./coi-serviceworker.js")
      .then((registration) => {
        const reloadOnce = () => {
          window.sessionStorage.setItem(reloadedKey, "true");
          window.location.reload();
        };

        if (registration.active && !navigator.serviceWorker.controller) {
          reloadOnce();
          return;
        }

        const worker = registration.installing || registration.waiting;
        if (worker) {
          worker.addEventListener("statechange", () => {
            if (worker.state === "activated") {
              reloadOnce();
            }
          });
        }
      })
      .catch((err) => {
        console.warn("[coi-serviceworker] registration failed:", err);
      });
  })();
}
