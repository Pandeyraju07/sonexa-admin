package com.sonexa.admin.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.sonexa.admin.ui.theme.AdminBg
import com.sonexa.admin.ui.theme.AdminBorder
import com.sonexa.admin.ui.theme.AdminCard
import com.sonexa.admin.ui.theme.AdminDanger
import com.sonexa.admin.ui.theme.AdminMuted
import com.sonexa.admin.ui.theme.AdminPurpleLight
import com.sonexa.admin.ui.theme.AdminText
import com.sonexa.admin.ui.viewmodel.AdminTracksViewModel
import com.sonexa.admin.ui.viewmodel.UiState

@Composable
fun AdminTracksScreen(
    onBack: () -> Unit,
    viewModel: AdminTracksViewModel = viewModel()
) {
    val context = LocalContext.current
    val state by viewModel.tracks.collectAsState()
    val message by viewModel.message.collectAsState()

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
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = AdminText)
            }
            Text("Tracks", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = AdminText)
        }

        when (val s = state) {
            is UiState.Loading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AdminPurpleLight)
            }
            is UiState.Error -> Text(s.message, color = AdminMuted, modifier = Modifier.padding(16.dp))
            is UiState.Ready -> LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(s.data, key = { it.dbId }) { track ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(AdminCard)
                            .border(1.dp, AdminBorder, RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = track.coverUrl,
                            contentDescription = null,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(10.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(track.title, fontWeight = FontWeight.Bold, color = AdminText, fontSize = 14.sp)
                            Text("${track.artistName} • ${track.albumTitle}", color = AdminMuted, fontSize = 12.sp)
                        }
                        IconButton(onClick = { viewModel.toggleTrending(track) }) {
                            Icon(
                                if (track.trending) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = "Trending",
                                tint = AdminPurpleLight
                            )
                        }
                        IconButton(onClick = { viewModel.delete(track.dbId) }) {
                            Icon(Icons.Default.Delete, "Delete", tint = AdminDanger)
                        }
                    }
                }
            }
        }
    }
}
