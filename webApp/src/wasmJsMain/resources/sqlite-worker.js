/*
 * Web Worker implementing the androidx.sqlite:sqlite-web (WebWorkerSQLiteDriver) protocol
 * backed by @sqlite.org/sqlite-wasm + OPFS, with automatic prepopulated DB seeding.
 */
importScripts("./sqlite3.js");

const PREPOPULATED_DB_URL =
    "./composeResources/merrpatenten.shared_core.design_system.generated.resources/files/dpshtrr_questionnaire.db";

let sqlite3Promise = null;
let nextDbId = 1;
let nextStmtId = 1;
const databases = new Map();
const statements = new Map();

function getSqlite3() {
    if (!sqlite3Promise) {
        sqlite3Promise = self.sqlite3InitModule({
            locateFile: (file) => "./" + file,
        });
    }
    return sqlite3Promise;
}

async function seedOpfsIfNeeded(fileName) {
    if (!fileName || fileName === ":memory:") return false;
    if (!self.navigator || !self.navigator.storage || !self.navigator.storage.getDirectory) {
        return false;
    }
    try {
        const root = await self.navigator.storage.getDirectory();
        const cleanName = fileName.replace(/^\/+/, "");
        let needsSeed = false;
        let fileHandle;
        try {
            fileHandle = await root.getFileHandle(cleanName, { create: false });
            const file = await fileHandle.getFile();
            if (file.size === 0) {
                needsSeed = true;
            }
        } catch (_) {
            fileHandle = await root.getFileHandle(cleanName, { create: true });
            needsSeed = true;
        }
        if (needsSeed) {
            const response = await fetch(PREPOPULATED_DB_URL);
            if (!response.ok) {
                throw new Error("Failed to fetch prepopulated database: HTTP " + response.status);
            }
            const bytes = new Uint8Array(await response.arrayBuffer());
            if (typeof fileHandle.createSyncAccessHandle === "function") {
                const accessHandle = await fileHandle.createSyncAccessHandle();
                try {
                    accessHandle.truncate(0);
                    accessHandle.write(bytes, { at: 0 });
                    accessHandle.flush();
                } finally {
                    accessHandle.close();
                }
            } else if (typeof fileHandle.createWritable === "function") {
                const writable = await fileHandle.createWritable();
                await writable.write(bytes);
                await writable.close();
            }
        }
        return true;
    } catch (e) {
        console.warn("OPFS seeding unavailable, falling back to in-memory DB:", e);
        return false;
    }
}

async function openDatabase(fileName) {
    const sqlite3 = await getSqlite3();
    const isMemory = !fileName || fileName === ":memory:";
    let db;

    if (!isMemory && sqlite3.oo1.OpfsDb) {
        const seeded = await seedOpfsIfNeeded(fileName);
        if (seeded) {
            const cleanName = fileName.replace(/^\/+/, "");
            db = new sqlite3.oo1.OpfsDb("/" + cleanName, "c");
        }
    }

    if (!db) {
        db = new sqlite3.oo1.DB(":memory:", "c");
        if (!isMemory) {
            try {
                const response = await fetch(PREPOPULATED_DB_URL);
                if (response.ok) {
                    const bytes = new Uint8Array(await response.arrayBuffer());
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
