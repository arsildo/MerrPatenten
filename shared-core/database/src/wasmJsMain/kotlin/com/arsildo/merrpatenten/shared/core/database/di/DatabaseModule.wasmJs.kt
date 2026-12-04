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

private fun createSqliteWorker(): Worker = Worker("./sqlite-worker.js")

internal fun getDatabaseBuilder(): RoomDatabase.Builder<MerrPatentenDatabase> =
    Room.databaseBuilder<MerrPatentenDatabase>(name = WEB_DATABASE_NAME)
        .setDriver(WebWorkerSQLiteDriver(createSqliteWorker()))
        .setQueryCoroutineContext(Dispatchers.Default)

actual val platformDatabaseModule: Module = module {
    single { getDatabaseBuilder() }
}
