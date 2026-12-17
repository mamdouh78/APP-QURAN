package com.rafiq.quran.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.rafiq.quran.adhkar.AdhkarReminderReceiver
import com.rafiq.quran.ui.home.HomeScreen
import com.rafiq.quran.ui.hub.LibraryHubScreen
import com.rafiq.quran.ui.hub.LibrarySubTab
import com.rafiq.quran.ui.hub.MoreHubScreen
import com.rafiq.quran.ui.hub.MoreSubTab
import com.rafiq.quran.ui.mushaf.MushafScreen
import com.rafiq.quran.ui.radio.RadioViewModel
import com.rafiq.quran.ui.splash.SplashScreen

private const val SPLASH_ROUTE = "splash"

enum class RafiqRoute(
    val route: String,
    val titleAr: String,
    val icon: ImageVector
) {
    HOME("home", "الرئيسية", Icons.Rounded.Home),
    MUSHAF("mushaf", "المصحف", Icons.Rounded.MenuBook),
    LIBRARY("library", "المكتبة", Icons.Rounded.LibraryMusic),
    MORE("more", "المزيد", Icons.Rounded.GridView)
}

@Composable
fun RafiqNavHost(
    pendingNavTarget: String? = null,
    onPendingNavTargetConsumed: () -> Unit = {}
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: SPLASH_ROUTE
    val sharedRadioViewModel: RadioViewModel = hiltViewModel()

    var librarySubTab by rememberSaveable { mutableStateOf(LibrarySubTab.RADIO) }
    var moreSubTab by rememberSaveable { mutableStateOf(MoreSubTab.MENU) }
    var pendingMushafPage by rememberSaveable { mutableStateOf<Int?>(null) }
    var openMushafIndexTick by rememberSaveable { mutableIntStateOf(0) }
    var isMushafFullScreen by rememberSaveable { mutableStateOf(true) }
    var mushafOverlayNavHeightPx by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val overlayBottomNavPadding = with(density) { mushafOverlayNavHeightPx.toDp() }

    fun navigateToTab(route: RafiqRoute) {
        if (route != RafiqRoute.MUSHAF) {
            isMushafFullScreen = false
        }
        if (route == RafiqRoute.MORE && currentRoute == RafiqRoute.MORE.route) {
            moreSubTab = MoreSubTab.MENU
        }
        navController.navigate(route.route) {
            popUpTo(RafiqRoute.HOME.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    LaunchedEffect(pendingNavTarget, currentRoute) {
        if (currentRoute != SPLASH_ROUTE && pendingNavTarget == AdhkarReminderReceiver.NAV_TARGET_ADHKAR) {
            librarySubTab = LibrarySubTab.ADHKAR
            navigateToTab(RafiqRoute.LIBRARY)
            onPendingNavTargetConsumed()
        }
    }

    val isOnMushaf = currentRoute == RafiqRoute.MUSHAF.route
    val hideScaffoldBottomBar = currentRoute == SPLASH_ROUTE || isOnMushaf

    Scaffold(
        contentWindowInsets = if (hideScaffoldBottomBar) WindowInsets(0) else ScaffoldDefaults.contentWindowInsets,
        bottomBar = {
            if (!hideScaffoldBottomBar) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    RafiqRoute.entries.forEach { destination ->
                        NavigationBarItem(
                            selected = currentRoute == destination.route,
                            onClick = {
                                if (destination == RafiqRoute.MUSHAF && pendingMushafPage == null) {
                                    openMushafIndexTick++
                                }
                                navigateToTab(destination)
                            },
                            icon = { Icon(destination.icon, contentDescription = destination.titleAr) },
                            label = { Text(destination.titleAr, fontSize = 11.sp, maxLines = 1) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            NavHost(
                navController = navController,
                startDestination = SPLASH_ROUTE,
                modifier = Modifier.fillMaxSize()
            ) {
                composable(SPLASH_ROUTE) {
                    SplashScreen(
                        onSplashFinished = {
                            navController.navigate(RafiqRoute.HOME.route) {
                                popUpTo(SPLASH_ROUTE) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    )
                }
                composable(RafiqRoute.HOME.route) {
                    HomeScreen(
                        onOpenMushaf = {
                            openMushafIndexTick++
                            navigateToTab(RafiqRoute.MUSHAF)
                        },
                        onOpenMushafPage = { page ->
                            pendingMushafPage = page
                            navigateToTab(RafiqRoute.MUSHAF)
                        },
                        onOpenPrayer = {
                            moreSubTab = MoreSubTab.PRAYER
                            navigateToTab(RafiqRoute.MORE)
                        },
                        onOpenAdhkar = {
                            librarySubTab = LibrarySubTab.ADHKAR
                            navigateToTab(RafiqRoute.LIBRARY)
                        },
                        onOpenRadio = {
                            librarySubTab = LibrarySubTab.RADIO
                            navigateToTab(RafiqRoute.LIBRARY)
                        },
                        onOpenRecitation = {
                            librarySubTab = LibrarySubTab.RECITATION
                            navigateToTab(RafiqRoute.LIBRARY)
                        },
                        onOpenBooks = {
                            librarySubTab = LibrarySubTab.BOOKS
                            navigateToTab(RafiqRoute.LIBRARY)
                        },
                        onOpenMutashabihat = {
                            moreSubTab = MoreSubTab.MUTASHABIHAT
                            navigateToTab(RafiqRoute.MORE)
                        },
                        onOpenFavorites = {
                            librarySubTab = LibrarySubTab.FAVORITES
                            navigateToTab(RafiqRoute.LIBRARY)
                        },
                        onOpenWirdReminder = {
                            moreSubTab = MoreSubTab.WIRD_REMINDER
                            navigateToTab(RafiqRoute.MORE)
                        },
                        onOpenCalendar = {
                            moreSubTab = MoreSubTab.CALENDAR
                            navigateToTab(RafiqRoute.MORE)
                        },
                        onOpenStats = {
                            moreSubTab = MoreSubTab.STATS
                            navigateToTab(RafiqRoute.MORE)
                        },
                        onOpenSettings = {
                            moreSubTab = MoreSubTab.SETTINGS
                            navigateToTab(RafiqRoute.MORE)
                        },
                        radioViewModel = sharedRadioViewModel
                    )
                }
                composable(RafiqRoute.MUSHAF.route) {
                    MushafScreen(
                        targetPageToOpen = pendingMushafPage,
                        openIndexTrigger = openMushafIndexTick,
                        onTargetPageConsumed = { pendingMushafPage = null },
                        onFullScreenChanged = { isMushafFullScreen = it },
                        onOpenAllMutashabihat = {
                            moreSubTab = MoreSubTab.MUTASHABIHAT
                            navigateToTab(RafiqRoute.MORE)
                        },
                        overlayBottomNavPadding = overlayBottomNavPadding
                    )
                }
                composable(RafiqRoute.LIBRARY.route) {
                    LibraryHubScreen(
                        activeTab = librarySubTab,
                        onSelectTab = { librarySubTab = it },
                        onOpenMushafPage = { page ->
                            pendingMushafPage = page
                            navigateToTab(RafiqRoute.MUSHAF)
                        },
                        onOpenReminderSettings = {
                            moreSubTab = MoreSubTab.WIRD_REMINDER
                            navigateToTab(RafiqRoute.MORE)
                        },
                        radioViewModel = sharedRadioViewModel
                    )
                }
                composable(RafiqRoute.MORE.route) {
                    MoreHubScreen(
                        activeTab = moreSubTab,
                        onSelectTab = { moreSubTab = it },
                        onOpenLibraryTab = { tab ->
                            librarySubTab = tab
                            navigateToTab(RafiqRoute.LIBRARY)
                        },
                        onOpenMushafPage = { page ->
                            pendingMushafPage = page
                            navigateToTab(RafiqRoute.MUSHAF)
                        }
                    )
                }
            }

            if (isOnMushaf) {
                AnimatedVisibility(
                    visible = !isMushafFullScreen,
                    enter = fadeIn() + slideInVertically { it },
                    exit = fadeOut() + slideOutVertically { it },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .onSizeChanged { mushafOverlayNavHeightPx = it.height }
                ) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        RafiqRoute.entries.forEach { destination ->
                            NavigationBarItem(
                                selected = currentRoute == destination.route,
                                onClick = {
                                    if (destination == RafiqRoute.MUSHAF && pendingMushafPage == null) {
                                        openMushafIndexTick++
                                    }
                                    navigateToTab(destination)
                                },
                                icon = { Icon(destination.icon, contentDescription = destination.titleAr) },
                                label = { Text(destination.titleAr, fontSize = 11.sp, maxLines = 1) }
                            )
                        }
                    }
                }
            }
        }
    }
}

