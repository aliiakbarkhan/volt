package com.volt.music.ui

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.volt.music.ui.components.MiniPlayer
import com.volt.music.ui.components.VoltBottomBar
import com.volt.music.ui.navigation.VoltRoutes
import com.volt.music.ui.navigation.VoltTab
import com.volt.music.ui.screens.home.HomeScreen
import com.volt.music.ui.screens.library.AlbumDetailScreen
import com.volt.music.ui.screens.library.ArtistDetailScreen
import com.volt.music.ui.screens.library.LikedSongsScreen
import com.volt.music.ui.screens.library.PlaylistDetailScreen
import com.volt.music.ui.screens.library.YourLibraryScreen
import com.volt.music.ui.screens.nowplaying.NowPlayingScreen
import com.volt.music.ui.screens.profile.ProfileSettingsScreen
import com.volt.music.ui.screens.search.SearchScreen
import com.volt.music.ui.theme.LocalVoltPalette
import com.volt.music.ui.theme.VoltTheme

private val EnterEasing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
private val ExitEasing = CubicBezierEasing(0.3f, 0.0f, 1.0f, 1.0f)

@Composable
fun VoltRootApp(
    openNowPlayingFromNotification: Boolean,
    onConsumedNowPlayingTrigger: () -> Unit,
    rootViewModel: MainRootViewModel = hiltViewModel()
) {
    val settings by rootViewModel.settings.collectAsStateWithLifecycle()
    val playbackState by rootViewModel.playbackState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var showNowPlaying by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(openNowPlayingFromNotification) {
        if (openNowPlayingFromNotification) {
            showNowPlaying = true
            onConsumedNowPlayingTrigger()
        }
    }

    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { treeUri ->
        if (treeUri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    treeUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            rootViewModel.onFolderSelected(treeUri)
        }
    }

    val openFolderPicker: () -> Unit = {
        folderPickerLauncher.launch(null)
    }

    VoltTheme(oledDeepBlack = settings.oledDeepBlack) {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route
        val palette = LocalVoltPalette.current

        val currentTab = when (currentRoute) {
            VoltRoutes.HOME -> VoltTab.HOME
            VoltRoutes.SEARCH -> VoltTab.SEARCH
            VoltRoutes.LIBRARY,
            VoltRoutes.LIKED_SONGS,
            VoltRoutes.ALBUM_DETAIL,
            VoltRoutes.ARTIST_DETAIL,
            VoltRoutes.PLAYLIST_DETAIL -> VoltTab.LIBRARY
            VoltRoutes.PROFILE -> VoltTab.PROFILE
            else -> VoltTab.HOME
        }

        val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val hasMiniPlayer = playbackState.currentSong != null
        val contentBottomPadding = navBarBottomPadding + if (hasMiniPlayer) 136.dp else 72.dp

        val navigateToTab: (VoltTab) -> Unit = { tab ->
            navController.navigate(tab.route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background)
        ) {
            NavHost(
                navController = navController,
                startDestination = VoltRoutes.HOME,
                modifier = Modifier.fillMaxSize()
            ) {
                composable(VoltRoutes.HOME) {
                    HomeScreen(
                        onOpenFolderPicker = openFolderPicker,
                        onOpenProfile = { navigateToTab(VoltTab.PROFILE) },
                        onOpenLikedSongs = { navController.navigate(VoltRoutes.LIKED_SONGS) },
                        onOpenAlbum = { album, artist ->
                            navController.navigate(VoltRoutes.albumDetail(album, artist))
                        },
                        onOpenArtist = { artist ->
                            navController.navigate(VoltRoutes.artistDetail(artist))
                        },
                        onOpenPlaylist = { id ->
                            navController.navigate(VoltRoutes.playlistDetail(id))
                        },
                        onSeeAllLibrary = { navigateToTab(VoltTab.LIBRARY) },
                        bottomContentPadding = contentBottomPadding
                    )
                }

                composable(VoltRoutes.SEARCH) {
                    SearchScreen(
                        onOpenFolderPicker = openFolderPicker,
                        onOpenAlbum = { album, artist ->
                            navController.navigate(VoltRoutes.albumDetail(album, artist))
                        },
                        onOpenArtist = { artist ->
                            navController.navigate(VoltRoutes.artistDetail(artist))
                        },
                        onOpenPlaylist = { id ->
                            navController.navigate(VoltRoutes.playlistDetail(id))
                        },
                        bottomContentPadding = contentBottomPadding
                    )
                }

                composable(VoltRoutes.LIBRARY) {
                    YourLibraryScreen(
                        onOpenFolderPicker = openFolderPicker,
                        onOpenAlbum = { album, artist ->
                            navController.navigate(VoltRoutes.albumDetail(album, artist))
                        },
                        onOpenArtist = { artist ->
                            navController.navigate(VoltRoutes.artistDetail(artist))
                        },
                        onOpenPlaylist = { id ->
                            navController.navigate(VoltRoutes.playlistDetail(id))
                        },
                        onOpenLikedSongs = { navController.navigate(VoltRoutes.LIKED_SONGS) },
                        bottomContentPadding = contentBottomPadding
                    )
                }

                composable(VoltRoutes.PROFILE) {
                    ProfileSettingsScreen(
                        onOpenFolderPicker = openFolderPicker,
                        bottomContentPadding = contentBottomPadding
                    )
                }

                composable(VoltRoutes.LIKED_SONGS) {
                    LikedSongsScreen(
                        onBack = { navController.popBackStack() },
                        onOpenAlbum = { album, artist ->
                            navController.navigate(VoltRoutes.albumDetail(album, artist))
                        },
                        onOpenArtist = { artist ->
                            navController.navigate(VoltRoutes.artistDetail(artist))
                        },
                        bottomContentPadding = contentBottomPadding
                    )
                }

                composable(
                    route = VoltRoutes.ALBUM_DETAIL,
                    arguments = listOf(
                        navArgument("albumName") { type = NavType.StringType },
                        navArgument("artistName") { type = NavType.StringType }
                    )
                ) {
                    AlbumDetailScreen(
                        onBack = { navController.popBackStack() },
                        onOpenAlbum = { album, artist ->
                            navController.navigate(VoltRoutes.albumDetail(album, artist))
                        },
                        onOpenArtist = { artist ->
                            navController.navigate(VoltRoutes.artistDetail(artist))
                        },
                        bottomContentPadding = contentBottomPadding
                    )
                }

                composable(
                    route = VoltRoutes.ARTIST_DETAIL,
                    arguments = listOf(
                        navArgument("artistName") { type = NavType.StringType }
                    )
                ) {
                    ArtistDetailScreen(
                        onBack = { navController.popBackStack() },
                        onOpenAlbum = { album, artist ->
                            navController.navigate(VoltRoutes.albumDetail(album, artist))
                        },
                        bottomContentPadding = contentBottomPadding
                    )
                }

                composable(
                    route = VoltRoutes.PLAYLIST_DETAIL,
                    arguments = listOf(
                        navArgument("playlistId") { type = NavType.LongType }
                    )
                ) {
                    PlaylistDetailScreen(
                        onBack = { navController.popBackStack() },
                        onOpenAlbum = { album, artist ->
                            navController.navigate(VoltRoutes.albumDetail(album, artist))
                        },
                        onOpenArtist = { artist ->
                            navController.navigate(VoltRoutes.artistDetail(artist))
                        },
                        bottomContentPadding = contentBottomPadding
                    )
                }
            }

            // Persistent Mini Player + Bottom Navigation Bar
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                if (hasMiniPlayer) {
                    MiniPlayer(
                        playbackState = playbackState,
                        onOpenNowPlaying = { showNowPlaying = true },
                        onTogglePlayPause = rootViewModel::togglePlayPause
                    )
                }
                VoltBottomBar(
                    currentTab = currentTab,
                    onSelectTab = navigateToTab
                )
            }

            // Full-Screen Now Playing Overlay
            AnimatedVisibility(
                visible = showNowPlaying,
                enter = slideInVertically(
                    animationSpec = tween(durationMillis = 240, easing = EnterEasing),
                    initialOffsetY = { it }
                ),
                exit = slideOutVertically(
                    animationSpec = tween(durationMillis = 160, easing = ExitEasing),
                    targetOffsetY = { it }
                )
            ) {
                BackHandler(enabled = showNowPlaying) {
                    showNowPlaying = false
                }
                NowPlayingScreen(
                    onCollapse = { showNowPlaying = false },
                    onOpenAlbum = { album, artist ->
                        navController.navigate(VoltRoutes.albumDetail(album, artist))
                    },
                    onOpenArtist = { artist ->
                        navController.navigate(VoltRoutes.artistDetail(artist))
                    }
                )
            }
        }
    }
}
