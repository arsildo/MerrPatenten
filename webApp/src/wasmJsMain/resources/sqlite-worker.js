/*
 * Web Worker implementing the androidx.sqlite:sqlite-web (WebWorkerSQLiteDriver) protocol
 * backed by @sqlite.org/sqlite-wasm's "opfs-sahpool" VFS, with automatic prepopulated DB seeding.
 *
 * opfs-sahpool needs neither SharedArrayBuffer nor COOP/COEP headers, so the page no longer has to
 * be cross-origin isolated (which on GitHub Pages meant a service worker plus a reload on first
 * visit). It does allow only one worker to hold the pool at a time; index.html serialises tabs with
 * a Web Lock, and installPool() retries briefly while a closing tab releases its handles.
 */
// sqlite-wasm always tries its legacy "opfs" VFS, which needs SharedArrayBuffer, and warns when it
// can't. That VFS isn't used here, so drop just that warning.
globalThis.sqlite3ApiConfig = {
    warn: (...args) => {
        if (!String(args[0]).startsWith("Ignoring inability to install OPFS sqlite3_vfs")) {
            console.warn(...args);
        }
    },
};
importScripts("./sqlite3.js");

const PREPOPULATED_DB_URL =
    "./composeResources/merrpatenten.shared_core.design_system.generated.resources/files/dpshtrr_questionnaire.db";

// The database Room opens; warmed up as soon as the worker starts (see bottom of file).
const MAIN_DB_NAME = "merrpatenten.db";

const POOL_OPTIONS = {
    name: "merrpatenten-sahpool",
    directory: ".merrpatenten-sahpool",
};

let nextDbId = 1;
let nextStmtId = 1;
const databases = new Map();
const statements = new Map();
const ensuredDbs = new Map();
let enginePromise = null;

function getEngine() {
    if (!enginePromise) {
        enginePromise = (async () => {
            const sqlite3 = await self.sqlite3InitModule({
                locateFile: (file) => "./" + file,
            });
            let pool = null;
            try {
                pool = await installPool(sqlite3);
            } catch (e) {
                console.warn("opfs-sahpool unavailable, falling back to in-memory DB:", e);
            }
            return { sqlite3, pool };
        })();
    }
    return enginePromise;
}

async function installPool(sqlite3) {
    if (!self.navigator?.storage?.getDirectory) {
        throw new Error("OPFS storage unavailable");
    }
    // Access handles of a tab that is closing or reloading can take a moment to be released.
    let lastError;
    for (let attempt = 0; attempt < 8; attempt++) {
        try {
            return await sqlite3.installOpfsSAHPoolVfs({ ...POOL_OPTIONS, forceReinitIfPreviouslyFailed: true });
        } catch (e) {
            lastError = e;
            if (e && (e.name === "SecurityError" || e.name === "NotSupportedError" || e.name === "TypeError")) {
                break;
            }
            if (attempt < 7) {
                await new Promise((resolve) => setTimeout(resolve, 100 * (attempt + 1)));
            }
        }
    }
    throw lastError;
}

function toPoolPath(fileName) {
    return "/" + fileName.replace(/^\/+/, "");
}

function isSqliteDb(bytes) {
    if (bytes.byteLength < 512 || bytes.byteLength % 512 !== 0) return false;
    const header = "SQLite format 3";
    for (let i = 0; i < header.length; i++) {
        if (bytes[i] !== header.charCodeAt(i)) return false;
    }
    return true;
}

// Database written by the previous "opfs" VFS (a plain file at the OPFS root), if any.
async function readLegacyOpfsDb(fileName) {
    try {
        const root = await navigator.storage.getDirectory();
        const handle = await root.getFileHandle(fileName.replace(/^\/+/, ""), { create: false });
        const bytes = new Uint8Array(await (await handle.getFile()).arrayBuffer());
        return isSqliteDb(bytes) ? bytes : null;
    } catch (e) {
        if (e && e.name === "NotFoundError") {
            return null;
        }
        throw e;
    }
}

async function fetchPrepopulatedDb() {
    const response = await fetch(PREPOPULATED_DB_URL);
    if (!response.ok) {
        throw new Error("Failed to fetch prepopulated database: HTTP " + response.status);
    }
    return new Uint8Array(await response.arrayBuffer());
}

// Makes sure the pool holds the database: migrated from the legacy OPFS file, or seeded.
// The legacy file is left in place as a backup.
function ensurePoolDb(pool, fileName) {
    const path = toPoolPath(fileName);
    if (!ensuredDbs.has(path)) {
        ensuredDbs.set(path, (async () => {
            if (pool.getFileNames().includes(path)) return;
            const bytes = (await readLegacyOpfsDb(fileName)) || (await fetchPrepopulatedDb());
            pool.importDb(path, bytes);
        })().catch((e) => {
            ensuredDbs.delete(path);
            throw e;
        }));
    }
    return ensuredDbs.get(path);
}

async function openDatabase(fileName) {
    const { sqlite3, pool } = await getEngine();
    const isMemory = !fileName || fileName === ":memory:";
    let db;

    if (!isMemory && pool) {
        try {
            await ensurePoolDb(pool, fileName);
            db = new pool.OpfsSAHPoolDb(toPoolPath(fileName));
        } catch (e) {
            console.warn("Failed to open persistent DB, falling back to in-memory DB:", e);
        }
    }

    if (!db) {
        db = new sqlite3.oo1.DB(":memory:", "c");
        if (!isMemory) {
            try {
                const bytes = await fetchPrepopulatedDb();
                const p = sqlite3.wasm.allocFromTypedArray(bytes);
                const rc = sqlite3.capi.sqlite3_deserialize(
                    db.pointer,
                    "main",
                    p,
                    bytes.byteLength,
                    bytes.byteLength,
                    sqlite3.capi.SQLITE_DESERIALIZE_FREEONCLOSE |
                        sqlite3.capi.SQLITE_DESERIALIZE_RESIZEABLE
                );
                if (rc !== 0) {
                    sqlite3.wasm.dealloc(p);
                }
            } catch (e) {
                console.warn("Failed to deserialize prepopulated DB into memory:", e);
            }
        }
    }

    const databaseId = nextDbId++;
    databases.set(databaseId, { db, sqlite3 });
    return { databaseId };
}

function prepareStatement(databaseId, sql) {
    const entry = databases.get(databaseId);
    if (!entry) {
        throw new Error("Database not found: " + databaseId);
    }
    const { db, sqlite3 } = entry;
    const stmt = db.prepare(sql);
    const statementId = nextStmtId++;
    const parameterCount = sqlite3.capi.sqlite3_bind_parameter_count(stmt.pointer);
    const columnCount = stmt.columnCount;
    const columnNames = [];
    for (let i = 0; i < columnCount; i++) {
        columnNames.push(stmt.getColumnName(i));
    }
    statements.set(statementId, { stmt, sqlite3, databaseId, columnCount });
    return { statementId, parameterCount, columnNames };
}

function stepStatement(statementId, bindings) {
    const entry = statements.get(statementId);
    if (!entry) {
        throw new Error("Statement not found: " + statementId);
    }
    const { stmt, sqlite3, columnCount } = entry;
    stmt.reset(true);

    if (bindings && bindings.length > 0) {
        for (let i = 0; i < bindings.length; i++) {
            const value = bindings[i];
            const idx = i + 1;
            if (value === null || value === undefined) {
                stmt.bind(idx, null);
            } else if (value instanceof Uint8Array) {
                stmt.bind(idx, value);
            } else {
                stmt.bind(idx, value);
            }
        }
    }

    const rows = [];
    let columnTypes = new Array(columnCount).fill(5); // SQLITE_NULL = 5
    let typesCaptured = false;

    while (stmt.step()) {
        if (!typesCaptured && columnCount > 0) {
            columnTypes = [];
            for (let c = 0; c < columnCount; c++) {
                columnTypes.push(sqlite3.capi.sqlite3_column_type(stmt.pointer, c));
            }
            typesCaptured = true;
        }
        const row = [];
        for (let c = 0; c < columnCount; c++) {
            row.push(stmt.get(c));
        }
        rows.push(row);
    }

    return { rows, columnTypes };
}

function closeResource(data) {
    if (data.statementId !== undefined && data.statementId !== null) {
        const entry = statements.get(data.statementId);
        if (entry) {
            try {
                entry.stmt.finalize();
            } catch (_) {}
            statements.delete(data.statementId);
        }
    } else if (data.databaseId !== undefined && data.databaseId !== null) {
        const entry = databases.get(data.databaseId);
        if (entry) {
            for (const [stmtId, s] of statements.entries()) {
                if (s.databaseId === data.databaseId) {
                    try {
                        s.stmt.finalize();
                    } catch (_) {}
                    statements.delete(stmtId);
                }
            }
            try {
                entry.db.close();
            } catch (_) {}
            databases.delete(data.databaseId);
        }
    }
    return {};
}

self.onmessage = async (event) => {
    const msg = event.data;
    const id = msg.id;
    const data = msg.data;
    try {
        let result;
        switch (data.cmd) {
            case "open":
                result = await openDatabase(data.fileName);
                break;
            case "prepare":
                result = prepareStatement(data.databaseId, data.sql);
                break;
            case "step":
                result = stepStatement(data.statementId, data.bindings);
                break;
            case "close":
                result = closeResource(data);
                break;
            default:
                throw new Error("Unknown SQLite worker command: " + data.cmd);
        }
        self.postMessage({ id, data: result });
    } catch (err) {
        const message = err && err.message ? err.message : String(err);
        self.postMessage({ id, error: message });
    }
};

// Warm up while the page is still downloading and compiling the app: load SQLite, claim the pool
// and seed/migrate the database, so Room's first "open" is (nearly) instant.
getEngine()
    .then(({ pool }) => pool && ensurePoolDb(pool, MAIN_DB_NAME))
    .catch((e) => console.warn("SQLite warm-up failed:", e));
