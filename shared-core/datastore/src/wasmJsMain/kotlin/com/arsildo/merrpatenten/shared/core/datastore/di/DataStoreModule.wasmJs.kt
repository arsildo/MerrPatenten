package com.arsildo.merrpatenten.shared.core.datastore.di

import com.arsildo.merrpatenten.shared.core.datastore.createDataStoreWeb
import org.koin.core.module.Module
import org.koin.dsl.module

actual val dataStoreModule: Module = module {
    single { createDataStoreWeb() }
}
