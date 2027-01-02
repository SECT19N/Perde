package dev.section.ui.tv

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.tv.material3.DrawerValue
import androidx.tv.material3.ModalNavigationDrawer
import dev.section.domain.catalog.TitleKind
import dev.section.domain.profile.Appearance
import dev.section.domain.profile.Profiles
import dev.section.presentation.catalog.BrowseViewModel
import dev.section.presentation.catalog.GenresViewModel
import dev.section.presentation.catalog.HomeViewModel
import dev.section.presentation.catalog.Load
import dev.section.presentation.catalog.PeopleViewModel
import dev.section.presentation.catalog.PersonViewModel
import dev.section.presentation.catalog.TitleViewModel
import dev.section.presentation.profile.ProfilesViewModel
import dev.section.ui.common.R
import dev.section.ui.tv.browse.BrowsePage
import dev.section.ui.tv.browse.TitlesPage
import dev.section.ui.tv.home.HomePage
import dev.section.ui.tv.lists.ListsPage
import dev.section.ui.tv.navigation.LeaveDialog
import dev.section.ui.tv.navigation.MenuItem
import dev.section.ui.tv.navigation.SideMenu
import dev.section.ui.tv.navigation.TvNavigator
import dev.section.ui.tv.navigation.TvRoute
import dev.section.ui.tv.person.PersonPage
import dev.section.ui.tv.profile.ProfilesPage
import dev.section.ui.tv.profile.WelcomePage
import dev.section.ui.tv.search.SearchPage
import dev.section.ui.tv.settings.SettingsPage
import dev.section.ui.tv.shell.EmptyPage
import dev.section.ui.tv.shell.Scrim
import dev.section.ui.tv.theme.PerdeTvTheme
import dev.section.ui.tv.theme.colors
import dev.section.ui.tv.title.TitlePage
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** The TV UI. */
@Composable
fun TvApp(appName: String) {
    val model = koinViewModel<ProfilesViewModel>()
    val profiles by model.profiles.collectAsState()
    val profile = profiles?.selected
    val language = Locale.current.language
    LaunchedEffect(profile?.language) {
        if (profile != null && profile.language != language) {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(profile.language))
        }
    }
    PerdeTvTheme(profile?.appearance ?: Appearance()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(colors.background),
        ) {
            profiles?.let { TvContent(it, model, appName) }
        }
    }
}

@Composable
private fun TvContent(profiles: Profiles, model: ProfilesViewModel, appName: String) {
    val stack =
        rememberNavBackStack(if (profiles.selected == null) TvRoute.Welcome else TvRoute.Home)
    val navigator = remember(stack) { TvNavigator(stack) }
    var leaving by remember { mutableStateOf(false) }
    BackHandler(enabled = navigator.isAtRoot) { leaving = true }
    if (leaving) {
        val activity = LocalActivity.current
        LeaveDialog(onLeave = { activity?.finish() }, onStay = { leaving = false })
    }
    val page = stack.last()
    val profile = profiles.selected
    ModalNavigationDrawer(
        drawerContent = {
            if (profile != null && page.hasMenu) {
                SideMenu(
                    isOpen = it == DrawerValue.Open,
                    profile,
                    MenuItem.entries.find { item -> item.route::class == page::class },
                    navigator::select,
                    onProfiles = { navigator.open(TvRoute.Profiles) },
                )
            }
        },
        scrimBrush = SolidColor(Scrim),
    ) { Pages(stack, navigator, profiles, model, appName) }
}

private val NavKey.hasMenu
    get() = this is TvRoute.Browse || MenuItem.entries.any { it.route::class == this::class }

@Composable
private fun Pages(
    stack: List<NavKey>,
    navigator: TvNavigator,
    profiles: Profiles,
    model: ProfilesViewModel,
    appName: String,
) {
    val profile = profiles.selected
    val language = Locale.current.language
    val titlesPage = @Composable { name: String, kind: TitleKind ->
        Page(hasMenu = true) {
            TitlesPage(
                name,
                kind,
                koinViewModel<BrowseViewModel>(key = "titles $language") { parametersOf(language) },
                koinViewModel<GenresViewModel>(key = "genres $language") {
                    parametersOf(
                        kind,
                        language
                    )
                },
                navigator::open,
            )
        }
    }
    NavDisplay(
        backStack = stack,
        onBack = navigator::back,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(150)) },
        popTransitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(150)) },
        predictivePopTransitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(150)) },
        entryProvider = entryProvider {
            entry<TvRoute.Welcome> {
                val home = koinViewModel<HomeViewModel>(key = language) { parametersOf(language) }
                val titles by home.titles.collectAsState()
                Page {
                    WelcomePage(
                        appName,
                        (titles as? Load.Ready)?.value?.topShows.orEmpty(),
                        onCreate = { new ->
                            model.update { it.save(new) }
                            navigator.openHome()
                        },
                    )
                }
            }
            entry<TvRoute.Profiles> {
                Page {
                    ProfilesPage(
                        profiles,
                        onSelect = { id ->
                            model.update { it.select(id) }
                            navigator.openHome()
                        },
                        onAdd = { new ->
                            model.update { it.save(new).select(new.id) }
                            navigator.openHome()
                        },
                    )
                }
            }
            entry<TvRoute.Search> {
                if (profile != null) {
                    Page(hasMenu = true) {
                        SearchPage(
                            koinViewModel<BrowseViewModel>(key = "titles $language") {
                                parametersOf(
                                    language
                                )
                            },
                            koinViewModel<PeopleViewModel>(key = "people $language") {
                                parametersOf(
                                    language
                                )
                            },
                            genres = { kind ->
                                koinViewModel<GenresViewModel>(key = "$kind $language") {
                                    parametersOf(
                                        kind,
                                        language
                                    )
                                }
                            },
                            profile.recentSearches,
                            model::updateSelected,
                            navigator::open,
                        )
                    }
                }
            }
            entry<TvRoute.Home> {
                if (profile != null) {
                    Page(hasMenu = true) {
                        HomePage(
                            koinViewModel<HomeViewModel>(key = language) { parametersOf(language) },
                            profile.lists,
                            navigator::open,
                        )
                    }
                }
            }
            entry<TvRoute.Movies> {
                titlesPage(
                    stringResource(R.string.tab_movies),
                    TitleKind.Movie
                )
            }
            entry<TvRoute.Series> {
                titlesPage(
                    stringResource(R.string.tab_series),
                    TitleKind.Series
                )
            }
            entry<TvRoute.Live> { Page(hasMenu = true) { EmptyPage(stringResource(R.string.tab_live)) } }
            entry<TvRoute.Sports> { Page(hasMenu = true) { EmptyPage(stringResource(R.string.tab_sports)) } }
            entry<TvRoute.Lists> { (id) ->
                if (profile != null) {
                    Page(hasMenu = true) {
                        ListsPage(
                            id,
                            profile,
                            model::updateSelected,
                            navigator::open
                        )
                    }
                }
            }
            entry<TvRoute.Settings> {
                Page(hasMenu = true) {
                    SettingsPage(
                        profiles,
                        model::update,
                        onProfiles = { navigator.open(TvRoute.Profiles) })
                }
            }
            entry<TvRoute.Details> { (title) ->
                if (profile != null) {
                    Page {
                        TitlePage(
                            koinViewModel<TitleViewModel>(key = language) {
                                parametersOf(
                                    title,
                                    language
                                )
                            },
                            title,
                            profile,
                            model::updateSelected,
                            navigator::open,
                        )
                    }
                }
            }
            entry<TvRoute.Person> { person ->
                Page {
                    PersonPage(
                        koinViewModel<PersonViewModel>(key = language) {
                            parametersOf(
                                person.id,
                                language
                            )
                        },
                        person,
                        navigator::open,
                    )
                }
            }
            entry<TvRoute.Browse> { (list, name) ->
                Page(hasMenu = true) {
                    BrowsePage(
                        koinViewModel<BrowseViewModel>(key = language) { parametersOf(language) },
                        list,
                        name,
                        navigator::open,
                    )
                }
            }
        },
    )
}

/** Gives focus back to the last focused control when coming from the menu. */
@Composable
private fun Page(hasMenu: Boolean = false, content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .padding(start = if (hasMenu) 124.dp else 0.dp)
            .focusRestorer()
            .focusGroup(),
    ) { content() }
}
