package dev.section.presentation

import dev.section.presentation.catalog.BrowseViewModel
import dev.section.presentation.catalog.GenresViewModel
import dev.section.presentation.catalog.HomeViewModel
import dev.section.presentation.catalog.PeopleViewModel
import dev.section.presentation.catalog.PersonViewModel
import dev.section.presentation.catalog.TitleViewModel
import dev.section.presentation.profile.ProfilesViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val presentationModule = module {
    viewModelOf(::BrowseViewModel)
    viewModelOf(::GenresViewModel)
    viewModelOf(::HomeViewModel)
    viewModelOf(::PeopleViewModel)
    viewModelOf(::PersonViewModel)
    viewModelOf(::ProfilesViewModel)
    viewModelOf(::TitleViewModel)
}
