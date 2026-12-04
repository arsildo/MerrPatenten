package com.arsildo.merrpatenten.shared.core.database.di

import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.web.WebWorkerSQLiteDriver
import com.arsildo.merrpatenten.shared.core.database.MerrPatentenDatabase
import kotlinx.coroutines.Dispatchers
import org.koin.core.module.Module
import org.koin.dsl.module
import org.w3c.dom.Worker

internal const val WEB_DATABASE_NAME = "merrpatenten.db"

// index.html starts the worker before the app has even downloaded, so SQLite and the database are
// ready by the time Room opens it. Falls back to a fresh worker (e.g. when not served via index.html).
private fun createSqliteWorker(): Worker =
    js("(globalThis.takeSqliteWorker && globalThis.takeSqliteWorker()) || new Worker('./sqlite-worker.js')")

internal fun getDatabaseBuilder(): RoomDatabase.Builder<MerrPatentenDatabase> =
    Room.databaseBuilder<MerrPatentenDatabase>(name = WEB_DATABASE_NAME)
        .setDriver(WebWorkerSQLiteDriver(createSqliteWorker()))
        .setQueryCoroutineContext(Dispatchers.Default)

actual val platformDatabaseModule: Module = module {
    single { getDatabaseBuilder() }
}
