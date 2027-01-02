package dev.section.ui.mobile

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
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
import dev.section.designsystem.PerdeMotion
import dev.section.domain.catalog.TitleKind
import dev.section.domain.profile.Appearance
import dev.section.domain.profile.Profiles
import dev.section.presentation.catalog.BrowseViewModel
import dev.section.presentation.catalog.GenresViewModel
import dev.section.presentation.catalog.HomeViewModel
import dev.section.presentation.catalog.PeopleViewModel
import dev.section.presentation.catalog.PersonViewModel
import dev.section.presentation.catalog.TitleViewModel
import dev.section.presentation.profile.ProfilesViewModel
import dev.section.ui.common.R
import dev.section.ui.mobile.account.AccountPage
import dev.section.ui.mobile.appearance.AppearancePage
import dev.section.ui.mobile.browse.BrowsePage
import dev.section.ui.mobile.browse.TitlesTab
import dev.section.ui.mobile.home.HomePage
import dev.section.ui.mobile.lists.MyListPage
import dev.section.ui.mobile.lists.MyListsPage
import dev.section.ui.mobile.navigation.BottomBar
import dev.section.ui.mobile.navigation.DockedBar
import dev.section.ui.mobile.navigation.HideOnScroll
import dev.section.ui.mobile.navigation.MobileNavigator
import dev.section.ui.mobile.navigation.Route
import dev.section.ui.mobile.navigation.Tab
import dev.section.ui.mobile.onboarding.OnboardingStep
import dev.section.ui.mobile.person.PersonPage
import dev.section.ui.mobile.playback.PlaybackPage
import dev.section.ui.mobile.profile.NewProfileSheet
import dev.section.ui.mobile.search.SearchPage
import dev.section.ui.mobile.shell.TabPage
import dev.section.ui.mobile.theme.PerdeMobileTheme
import dev.section.ui.mobile.title.TitlePage
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun MobileApp(appName: String) {
    val model = koinViewModel<ProfilesViewModel>()
    val profiles by model.profiles.collectAsState()
    val profile = profiles?.selected
    val language = Locale.current.language
    LaunchedEffect(profile?.language) {
        if (profile != null && profile.language != language) {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(profile.language))
        }
    }
    PerdeMobileTheme(profile?.appearance ?: Appearance()) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            profiles?.let { MobileContent(it, model, appName) }
        }
    }
}

@Composable
private fun MobileContent(
    profiles: Profiles,
    model: ProfilesViewModel,
    appName: String,
) {
    val stack = rememberNavBackStack(if (profiles.selected == null) Route.Welcome else Route.Home)
    val navigator = remember(stack) { MobileNavigator(stack) }
    val density = LocalDensity.current
    val hideOnScroll =
        remember(density) { with(density) { HideOnScroll(90.dp.toPx(), 3.dp.toPx()) } }
    LaunchedEffect(stack.last()) { hideOnScroll.reset() }

    val appearance = profiles.selected?.appearance ?: Appearance()
    Box {
        Screens(
            stack,
            navigator,
            profiles,
            model,
            appName,
            Modifier.nestedScroll(hideOnScroll)
        )
        TabBar(
            floating = appearance.floatingToolbar,
            tab = navigator.currentTab,
            hidden = appearance.floatingToolbar && appearance.hideToolbar && hideOnScroll.hidden,
            onSelect = navigator::selectTab,
            onSearch = { navigator.open(Route.Search) },
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun Screens(
    stack: List<NavKey>,
    navigator: MobileNavigator,
    profiles: Profiles,
    model: ProfilesViewModel,
    appName: String,
    modifier: Modifier = Modifier
) {
    val profile = profiles.selected
    val language = Locale.current.language
    val openAccount = { navigator.open(Route.Account) }
    val openSearch =
        { navigator.open(Route.Search) }.takeUnless { profile?.appearance?.floatingToolbar == true }
    val tabPage = @Composable { title: String ->
        if (profile != null) TabPage(title, profile, openAccount, onSearch = openSearch)
    }
    val titlesTab = @Composable { title: String, kind: TitleKind ->
        if (profile != null) {
            TitlesTab(
                title,
                kind,
                koinViewModel<BrowseViewModel>(key = "titles $language") { parametersOf(language) },
                koinViewModel<GenresViewModel>(key = "genres $language") {
                    parametersOf(
                        kind,
                        language
                    )
                },
                profile,
                openAccount,
                openSearch,
                navigator::open,
            )
        }
    }
    NavDisplay(
        backStack = stack,
        modifier = modifier,
        onBack = navigator::back,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        transitionSpec = { screenEnter() togetherWith fadeOut(tween(150)) },
        popTransitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(150)) },
        predictivePopTransitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(150)) },
        entryProvider = entryProvider {
            entry<Route.Welcome> {
                var creating by remember { mutableStateOf(false) }
                if (creating) {
                    NewProfileSheet(
                        count = 0,
                        onCreate = { new ->
                            model.update { it.save(new) }
                            navigator.finishWelcome()
                        },
                        onDismiss = { creating = false },
                    )
                }
                OnboardingStep(
                    title = appName,
                    titleStyle = MaterialTheme.typography.displayLarge,
                    text = stringResource(R.string.welcome_tagline),
                    button = stringResource(R.string.continue_button),
                    onNext = { creating = true },
                )
            }
            entry<Route.Home> {
                if (profile != null) {
                    HomePage(
                        koinViewModel<HomeViewModel>(key = language) { parametersOf(language) },
                        appName,
                        profile,
                        openAccount,
                        openSearch,
                        model::updateSelected,
                        navigator::open,
                    )
                }
            }
            entry<Route.Movies> { titlesTab(stringResource(R.string.tab_movies), TitleKind.Movie) }
            entry<Route.Series> { titlesTab(stringResource(R.string.tab_series), TitleKind.Series) }
            entry<Route.Live> { tabPage(stringResource(R.string.tab_live)) }
            entry<Route.Sports> { tabPage(stringResource(R.string.tab_sports)) }
            entry<Route.Search> {
                if (profile != null) {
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
                        onBack = navigator::back,
                    )
                }
            }
            entry<Route.MyLists> {
                if (profile != null) {
                    MyListsPage(
                        profile.lists,
                        model::updateSelected,
                        navigator::open,
                        onBack = navigator::back
                    )
                }
            }
            entry<Route.MyList> { (id) ->
                if (profile != null) MyListPage(
                    id,
                    profile,
                    model::updateSelected,
                    navigator::open,
                    onBack = navigator::back
                )
            }
            entry<Route.Details> { (title) ->
                if (profile != null) {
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
                        onBack = navigator::back,
                    )
                }
            }
            entry<Route.Person> { person ->
                PersonPage(
                    koinViewModel<PersonViewModel>(key = language) {
                        parametersOf(
                            person.id,
                            language
                        )
                    },
                    person,
                    profile?.appearance?.postersPerRow ?: 3,
                    navigator::open,
                    onBack = navigator::back,
                )
            }
            entry<Route.Browse> { (list, name) ->
                BrowsePage(
                    koinViewModel<BrowseViewModel>(key = language) { parametersOf(language) },
                    list,
                    name,
                    profile?.appearance?.postersPerRow ?: 3,
                    navigator::open,
                    onBack = navigator::back,
                )
            }
            entry<Route.Account> {
                AccountPage(
                    profiles,
                    model::update,
                    onLists = { navigator.open(Route.MyLists) },
                    onAppearance = { navigator.open(Route.Appearance) },
                    onPlayback = { navigator.open(Route.Playback) },
                    onBack = navigator::back,
                )
            }
            entry<Route.Appearance> {
                if (profile != null) {
                    AppearancePage(
                        profile.appearance,
                        onChange = { new -> model.updateSelected { it.copy(appearance = new) } },
                        onBack = navigator::back,
                    )
                }
            }
            entry<Route.Playback> {
                if (profile != null) {
                    PlaybackPage(
                        profile.playback,
                        onChange = { new -> model.updateSelected { it.copy(playback = new) } },
                        onBack = navigator::back,
                    )
                }
            }
        },
    )
}

private fun screenEnter() =
    fadeIn(tween(300)) + slideInVertically(tween(300, easing = LinearOutSlowInEasing)) { it / 60 }

/** Slides away while scrolling, and on screens that aren't a tab. */
@Composable
private fun TabBar(
    floating: Boolean,
    tab: Tab?,
    hidden: Boolean,
    onSelect: (Tab) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var lastTab by remember { mutableStateOf(tab ?: Tab.Home) }
    if (tab != null) lastTab = tab

    val away by animateFloatAsState(
        targetValue = if (tab == null || hidden) 1f else 0f,
        animationSpec = tween(450, easing = PerdeMotion.BarSlide),
        label = "bar",
    )
    val systemBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottom = (systemBar + 8.dp).coerceAtLeast(20.dp)
    if (away < 1f || (tab != null && !hidden)) {
        val slide = modifier.graphicsLayer { translationY = away * (bottom + 100.dp).toPx() }
        if (floating) {
            BottomBar(
                selected = lastTab,
                onSelect = onSelect,
                onSearch = onSearch,
                modifier = slide.padding(start = 16.dp, end = 16.dp, bottom = bottom),
            )
        } else {
            DockedBar(lastTab, onSelect, slide)
        }
    }
}
