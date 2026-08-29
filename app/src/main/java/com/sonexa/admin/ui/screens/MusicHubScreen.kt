package com.sonexa.admin.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sonexa.admin.ui.components.AdminListCard
import com.sonexa.admin.ui.components.AdminModuleTile
import com.sonexa.admin.ui.components.AdminSectionTitle
import com.sonexa.admin.ui.components.adminFieldColors
import com.sonexa.admin.ui.theme.AdminBg
import com.sonexa.admin.ui.theme.AdminMuted
import com.sonexa.admin.ui.theme.AdminPurpleLight
import com.sonexa.admin.ui.theme.AdminText
import com.sonexa.admin.ui.viewmodel.AdminOpsExtrasViewModel
import com.sonexa.admin.ui.viewmodel.UiState

enum class MusicSubTab { HOME, GENRES, PLAYLISTS, PODCASTS }

@Composable
fun MusicHubScreen(
    embedded: Boolean = false,
    onOpenSongs: () -> Unit,
    onOpenUpload: () -> Unit,
    onOpenArtists: () -> Unit,
    onOpenAlbums: () -> Unit,
    viewModel: AdminOpsExtrasViewModel = viewModel()
) {
    var tab by remember { mutableStateOf(MusicSubTab.HOME) }
    val context = LocalContext.current
    val message by viewModel.message.collectAsState()
    LaunchedEffect(message) {
        if (!message.isNullOrBlank()) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            viewModel.clearMessage()
        }
    }

    Column(
        modifier = if (embedded) {
            Modifier.fillMaxSize()
        } else {
            Modifier
                .fillMaxSize()
                .background(AdminBg)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        }
    ) {
        if (!embedded) {
            Text("Music", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = AdminText)
        }
        Text("Songs • Albums • Artists • Genres • Playlists • Podcasts", fontSize = 12.sp, color = AdminMuted)
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                MusicSubTab.HOME to "Overview",
                MusicSubTab.GENRES to "Genres",
                MusicSubTab.PLAYLISTS to "Playlists",
                MusicSubTab.PODCASTS to "Podcasts"
            ).forEach { (t, label) ->
                val selected = tab == t
                TextButton(onClick = { tab = t }) {
                    Text(label, color = if (selected) AdminPurpleLight else AdminMuted, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        when (tab) {
            MusicSubTab.HOME -> Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                AdminModuleTile("Songs", "Upload, publish, trending, delete", Icons.Default.LibraryMusic, onOpenSongs)
                Spacer(modifier = Modifier.height(10.dp))
                AdminModuleTile("Upload", "Replace audio, cover, metadata", Icons.Default.CloudUpload, onOpenUpload)
                Spacer(modifier = Modifier.height(10.dp))
                AdminModuleTile("Artists", "Profile, bio, verification, analytics", Icons.Default.Person, onOpenArtists)
                Spacer(modifier = Modifier.height(10.dp))
                AdminModuleTile("Albums", "Release date, label, tracks, visibility", Icons.Default.Album, onOpenAlbums)
                Spacer(modifier = Modifier.height(10.dp))
                AdminModuleTile("Genres", "Taxonomy & colors", Icons.Default.Category) { tab = MusicSubTab.GENRES }
                Spacer(modifier = Modifier.height(10.dp))
                AdminModuleTile("Playlists", "Featured, AI, mood, seasonal", Icons.Default.PlaylistPlay) { tab = MusicSubTab.PLAYLISTS }
                Spacer(modifier = Modifier.height(10.dp))
                AdminModuleTile("Podcasts", "Shows & episodes", Icons.Default.Mic) { tab = MusicSubTab.PODCASTS }
                Spacer(modifier = Modifier.height(24.dp))
            }
            MusicSubTab.GENRES -> GenresPanel(viewModel)
            MusicSubTab.PLAYLISTS -> PlaylistsPanel(viewModel)
            MusicSubTab.PODCASTS -> PodcastsPanel(viewModel)
        }
    }
}

@Composable
private fun GenresPanel(viewModel: AdminOpsExtrasViewModel) {
    val state by viewModel.genres.collectAsState()
    var name by remember { mutableStateOf("") }
    LaunchedEffect(Unit) { viewModel.loadGenres() }

    Column {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("New genre") },
                modifier = Modifier.weight(1f),
                colors = adminFieldColors()
            )
            TextButton(onClick = {
                if (name.isNotBlank()) {
                    viewModel.createGenre(name.trim())
                    name = ""
                }
            }) { Text("Add", color = AdminPurpleLight) }
        }
        Spacer(modifier = Modifier.height(12.dp))
        when (val s = state) {
            is UiState.Loading -> Text("Loading…", color = AdminMuted)
            is UiState.Error -> Text(s.message, color = AdminMuted)
            is UiState.Ready -> LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(s.data) { g ->
                    AdminListCard(g.name, "Order ${g.sortOrder}", g.color1)
                }
            }
        }
    }
}

@Composable
private fun PlaylistsPanel(viewModel: AdminOpsExtrasViewModel) {
    val state by viewModel.playlists.collectAsState()
    var title by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("featured") }
    LaunchedEffect(Unit) { viewModel.loadPlaylists() }

    Column {
        AdminSectionTitle("Create playlist", "Featured • Editorial • AI • Mood • Seasonal • Trending")
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title") },
            modifier = Modifier.fillMaxWidth(),
            colors = adminFieldColors()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("featured", "editorial", "ai", "mood", "seasonal", "trending").forEach { t ->
                val selected = type == t
                TextButton(onClick = { type = t }) {
                    Text(t.replaceFirstChar { it.uppercase() }, color = if (selected) AdminPurpleLight else AdminMuted)
                }
            }
        }
        TextButton(onClick = {
            if (title.isNotBlank()) {
                viewModel.createPlaylist(title.trim(), type)
                title = ""
            }
        }) { Text("Create ${type.replaceFirstChar { it.uppercase() }} Playlist", color = AdminPurpleLight) }
        Spacer(modifier = Modifier.height(12.dp))
        when (val s = state) {
            is UiState.Loading -> Text("Loading…", color = AdminMuted)
            is UiState.Error -> Text(s.message, color = AdminMuted)
            is UiState.Ready -> LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(s.data) { p ->
                    AdminListCard(p.title, p.subtitle.ifBlank { p.type }, p.type.uppercase())
                }
            }
        }
    }
}

@Composable
private fun PodcastsPanel(viewModel: AdminOpsExtrasViewModel) {
    val state by viewModel.podcasts.collectAsState()
    LaunchedEffect(Unit) { viewModel.loadPodcasts() }
    when (val s = state) {
        is UiState.Loading -> Text("Loading…", color = AdminMuted)
        is UiState.Error -> Text(s.message, color = AdminMuted)
        is UiState.Ready -> LazyColumn(
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (s.data.isEmpty()) {
                item { Text("No podcasts yet", color = AdminMuted) }
            }
            items(s.data) { p ->
                AdminListCard(p.title, "${p.host} • ${p.category}", "SHOW")
            }
        }
    }
}
