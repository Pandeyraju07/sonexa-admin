package com.sonexa.admin.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sonexa.admin.data.local.AdminSessionManager
import com.sonexa.admin.ui.components.AdminNavItem
import com.sonexa.admin.ui.components.AdminSpotifyShell
import com.sonexa.admin.ui.screens.AdminAlbumsScreen
import com.sonexa.admin.ui.screens.AdminArtistsScreen
import com.sonexa.admin.ui.screens.AdminDashboardScreen
import com.sonexa.admin.ui.screens.AdminLoginScreen
import com.sonexa.admin.ui.screens.AdminTracksScreen
import com.sonexa.admin.ui.screens.AdminUploadScreen
import com.sonexa.admin.ui.screens.AnalyticsHubScreen
import com.sonexa.admin.ui.screens.MusicHubScreen
import com.sonexa.admin.ui.screens.SettingsHubScreen
import com.sonexa.admin.ui.screens.UsersHubScreen
import com.sonexa.admin.ui.theme.AdminBg
import com.sonexa.admin.ui.viewmodel.AdminAuthViewModel

private enum class AdminRoot { LOGIN, SHELL }

private enum class AdminDetail { NONE, TRACKS, ARTISTS, ALBUMS }

@Composable
fun SonexaAdminApp() {
    val context = LocalContext.current
    val session = remember { AdminSessionManager.getInstance(context) }
    val authViewModel: AdminAuthViewModel = viewModel()
    var root by remember {
        mutableStateOf(if (session.isLoggedIn()) AdminRoot.SHELL else AdminRoot.LOGIN)
    }
    var nav by remember { mutableStateOf(AdminNavItem.HOME) }
    var detail by remember { mutableStateOf(AdminDetail.NONE) }
    var analyticsFocusAi by remember { mutableStateOf(false) }

    fun clearDetail() {
        detail = AdminDetail.NONE
    }

    BackHandler(enabled = root == AdminRoot.SHELL && detail != AdminDetail.NONE) {
        clearDetail()
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        color = AdminBg
    ) {
        Crossfade(targetState = root, label = "adminRoot") { current ->
            when (current) {
                AdminRoot.LOGIN -> AdminLoginScreen(
                    onLoggedIn = {
                        nav = AdminNavItem.HOME
                        detail = AdminDetail.NONE
                        root = AdminRoot.SHELL
                    },
                    viewModel = authViewModel
                )
                AdminRoot.SHELL -> {
                    if (detail != AdminDetail.NONE) {
                        when (detail) {
                            AdminDetail.TRACKS -> AdminTracksScreen(onBack = ::clearDetail)
                            AdminDetail.ARTISTS -> AdminArtistsScreen(onBack = ::clearDetail)
                            AdminDetail.ALBUMS -> AdminAlbumsScreen(onBack = ::clearDetail)
                            AdminDetail.NONE -> {}
                        }
                    } else {
                        AdminSpotifyShell(
                            selected = nav,
                            adminName = session.adminName ?: "Sonexa Official",
                            adminEmail = session.adminEmail.orEmpty(),
                            onSelect = {
                                nav = it
                                if (it != AdminNavItem.ANALYTICS) analyticsFocusAi = false
                            },
                            onLogout = {
                                authViewModel.logout { root = AdminRoot.LOGIN }
                            },
                            onUpgrade = { nav = AdminNavItem.MONETIZATION }
                        ) {
                            when (nav) {
                                AdminNavItem.HOME -> AdminDashboardScreen(
                                    adminName = session.adminName ?: session.adminEmail.orEmpty(),
                                    embedded = true,
                                    onOpenTracks = { detail = AdminDetail.TRACKS },
                                    onOpenUpload = { nav = AdminNavItem.UPLOAD },
                                    onOpenArtists = { detail = AdminDetail.ARTISTS },
                                    onOpenAlbums = { detail = AdminDetail.ALBUMS },
                                    onOpenPlaylists = { nav = AdminNavItem.LIBRARY },
                                    onOpenAi = {
                                        analyticsFocusAi = true
                                        nav = AdminNavItem.ANALYTICS
                                    },
                                    onLogout = {
                                        authViewModel.logout { root = AdminRoot.LOGIN }
                                    }
                                )
                                AdminNavItem.LIBRARY -> MusicHubScreen(
                                    embedded = true,
                                    onOpenSongs = { detail = AdminDetail.TRACKS },
                                    onOpenUpload = { nav = AdminNavItem.UPLOAD },
                                    onOpenArtists = { detail = AdminDetail.ARTISTS },
                                    onOpenAlbums = { detail = AdminDetail.ALBUMS }
                                )
                                AdminNavItem.UPLOAD -> AdminUploadScreen(
                                    embedded = true,
                                    onBack = { nav = AdminNavItem.HOME },
                                    onUploaded = {
                                        detail = AdminDetail.TRACKS
                                    }
                                )
                                AdminNavItem.ANALYTICS -> AnalyticsHubScreen(
                                    embedded = true,
                                    initialTab = if (analyticsFocusAi) "AI" else "Streams"
                                )
                                AdminNavItem.MONETIZATION -> UsersHubScreen(
                                    embedded = true,
                                    initialSection = "Premium"
                                )
                                AdminNavItem.AUDIENCE -> UsersHubScreen(
                                    embedded = true,
                                    initialSection = "Users"
                                )
                                AdminNavItem.CAMPAIGNS -> UsersHubScreen(
                                    embedded = true,
                                    initialSection = "Notify"
                                )
                                AdminNavItem.SETTINGS -> SettingsHubScreen(embedded = true)
                            }
                        }
                    }
                }
            }
        }
    }
}
