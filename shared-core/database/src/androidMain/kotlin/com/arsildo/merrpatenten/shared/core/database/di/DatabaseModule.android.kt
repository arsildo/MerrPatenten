package com.arsildo.merrpatenten.shared.core.database.di

import android.content.Context
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.arsildo.merrpatenten.shared.core.database.MerrPatentenDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import merrpatenten.shared_core.design_system.generated.resources.Res
import org.koin.core.module.Module
import org.koin.dsl.module

internal fun getDatabaseBuilder(context: Context): RoomDatabase.Builder<MerrPatentenDatabase> {
    val applicationContext = context.applicationContext
    val dbFile = applicationContext.getDatabasePath("merrpatenten.db")
    if (!dbFile.exists() || dbFile.length() == 0L) {
        dbFile.parentFile?.mkdirs()
        try {
            val bytes = runBlocking { Res.readBytes("files/dpshtrr_questionnaire.db") }
            dbFile.writeBytes(bytes)
        } catch (e: Exception) {
            println("Failed to copy pre-populated database on Android: ${e.message}")
        }
    }
    return Room.databaseBuilder<MerrPatentenDatabase>(
        context = applicationContext,
        name = dbFile.absolutePath,
    ).setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
}

actual val platformDatabaseModule: Module = module {
    single { getDatabaseBuilder(get()) }
}
