package dev.section.data

import dev.section.data.catalog.createCatalogRepository
import dev.section.data.profile.createProfileRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val dataModule = module {
    single { createCatalogRepository() }
    single { createProfileRepository(androidContext()) }
}
