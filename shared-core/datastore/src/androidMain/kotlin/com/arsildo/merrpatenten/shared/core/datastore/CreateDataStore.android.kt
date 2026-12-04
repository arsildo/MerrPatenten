package com.arsildo.merrpatenten.shared.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import okio.Path.Companion.toPath

fun createDataStoreAndroid(context: Context): DataStore<Preferences> = PreferenceDataStoreFactory.createWithPath(
    produceFile = { context.filesDir.resolve(DATA_STORE_FILE_NAME).absolutePath.toPath() },
)
