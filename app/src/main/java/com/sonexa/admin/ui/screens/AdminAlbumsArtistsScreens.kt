package com.sonexa.admin.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sonexa.admin.ui.components.adminFieldColors
import com.sonexa.admin.ui.theme.AdminBg
import com.sonexa.admin.ui.theme.AdminBorder
import com.sonexa.admin.ui.theme.AdminCard
import com.sonexa.admin.ui.theme.AdminMuted
import com.sonexa.admin.ui.theme.AdminPurpleLight
import com.sonexa.admin.ui.theme.AdminText
import com.sonexa.admin.ui.viewmodel.AdminCatalogExtrasViewModel
import com.sonexa.admin.ui.viewmodel.UiState

@Composable
fun AdminArtistsScreen(
    onBack: () -> Unit,
    viewModel: AdminCatalogExtrasViewModel = viewModel()
) {
    val context = LocalContext.current
    val state by viewModel.artists.collectAsState()
    val message by viewModel.message.collectAsState()
    var name by remember { mutableStateOf("") }
    var genre by remember { mutableStateOf("Pop") }

    LaunchedEffect(Unit) { viewModel.loadArtists() }
    LaunchedEffect(message) {
        if (!message.isNullOrBlank()) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            viewModel.clearMessage()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminBg)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = AdminText)
            }
            Text("Artists", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = AdminText)
        }

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Artist name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = adminFieldColors()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = genre,
            onValueChange = { genre = it },
            label = { Text("Genre") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = adminFieldColors()
        )
        TextButton(onClick = {
            if (name.isNotBlank()) {
                viewModel.createArtist(name.trim(), genre.trim().ifBlank { "Pop" })
                name = ""
            }
        }) {
            Text("Add artist", color = AdminPurpleLight, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(8.dp))
        when (val s = state) {
            is UiState.Loading -> Text("Loading…", color = AdminMuted)
            is UiState.Error -> Text(s.message, color = AdminMuted)
            is UiState.Ready -> LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(s.data) { artist ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(AdminCard)
                            .border(1.dp, AdminBorder, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text(artist.name, fontWeight = FontWeight.Bold, color = AdminText)
                        Text(artist.genre, fontSize = 12.sp, color = AdminMuted)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminAlbumsScreen(
    onBack: () -> Unit,
    viewModel: AdminCatalogExtrasViewModel = viewModel()
) {
    val context = LocalContext.current
    val state by viewModel.albums.collectAsState()
    val message by viewModel.message.collectAsState()
    var title by remember { mutableStateOf("") }
    var artist by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { viewModel.loadAlbums() }
    LaunchedEffect(message) {
        if (!message.isNullOrBlank()) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            viewModel.clearMessage()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminBg)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = AdminText)
            }
            Text("Albums", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = AdminText)
        }

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Album title") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = adminFieldColors()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = artist,
            onValueChange = { artist = it },
            label = { Text("Artist name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = adminFieldColors()
        )
        TextButton(onClick = {
            if (title.isNotBlank()) {
                viewModel.createAlbum(title.trim(), artist.trim().ifBlank { "Various Artists" })
                title = ""
            }
        }) {
            Text("Add album", color = AdminPurpleLight, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(8.dp))
        when (val s = state) {
            is UiState.Loading -> Text("Loading…", color = AdminMuted)
            is UiState.Error -> Text(s.message, color = AdminMuted)
            is UiState.Ready -> LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(s.data) { album ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(AdminCard)
                            .border(1.dp, AdminBorder, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text(album.title, fontWeight = FontWeight.Bold, color = AdminText)
                        Text("${album.artistName} • ${album.year}", fontSize = 12.sp, color = AdminMuted)
                    }
                }
            }
        }
    }
}
