package com.sonexa.admin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sonexa.admin.data.model.AdminDashboardResponse
import com.sonexa.admin.ui.components.AdminActionChip
import com.sonexa.admin.ui.components.AdminBarChartCard
import com.sonexa.admin.ui.components.AdminKpiCard
import com.sonexa.admin.ui.components.AdminListCard
import com.sonexa.admin.ui.components.AdminMetricRow
import com.sonexa.admin.ui.components.AdminSectionTitle
import com.sonexa.admin.ui.components.adminAccentFor
import com.sonexa.admin.ui.theme.AdminAmber
import com.sonexa.admin.ui.theme.AdminBg
import com.sonexa.admin.ui.theme.AdminBorder
import com.sonexa.admin.ui.theme.AdminCard
import com.sonexa.admin.ui.theme.AdminCyan
import com.sonexa.admin.ui.theme.AdminGreen
import com.sonexa.admin.ui.theme.AdminHeroGradient
import com.sonexa.admin.ui.theme.AdminMagenta
import com.sonexa.admin.ui.theme.AdminMuted
import com.sonexa.admin.ui.theme.AdminPurpleLight
import com.sonexa.admin.ui.theme.AdminText
import com.sonexa.admin.ui.viewmodel.AdminDashboardViewModel
import com.sonexa.admin.ui.viewmodel.UiState

@Composable
fun AdminDashboardScreen(
    adminName: String,
    embedded: Boolean = false,
    onOpenTracks: () -> Unit,
    onOpenUpload: () -> Unit,
    onOpenArtists: () -> Unit,
    onOpenAlbums: () -> Unit,
    onOpenPlaylists: () -> Unit = {},
    onOpenAi: () -> Unit = {},
    onLogout: () -> Unit,
    viewModel: AdminDashboardViewModel = viewModel()
) {
    val state by viewModel.dashboard.collectAsState()

    Column(
        modifier = if (embedded) {
            Modifier.fillMaxWidth()
        } else {
            Modifier
                .fillMaxSize()
                .background(AdminBg)
        }
    ) {
        when (val s = state) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AdminPurpleLight)
                }
            }
            is UiState.Error -> {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(s.message, color = AdminMuted)
                    IconButton(onClick = viewModel::refresh) {
                        Icon(Icons.Default.Refresh, null, tint = AdminPurpleLight)
                    }
                }
            }
            is UiState.Ready -> OpsDashboardContent(
                data = s.data,
                adminName = adminName,
                embedded = embedded,
                onRefresh = viewModel::refresh,
                onLogout = onLogout,
                onOpenUpload = onOpenUpload,
                onOpenArtists = onOpenArtists,
                onOpenAlbums = onOpenAlbums,
                onOpenTracks = onOpenTracks,
                onOpenPlaylists = onOpenPlaylists,
                onOpenAi = onOpenAi
            )
        }
    }
}

@Composable
private fun OpsDashboardContent(
    data: AdminDashboardResponse,
    adminName: String,
    embedded: Boolean = false,
    onRefresh: () -> Unit,
    onLogout: () -> Unit,
    onOpenUpload: () -> Unit,
    onOpenArtists: () -> Unit,
    onOpenAlbums: () -> Unit,
    onOpenTracks: () -> Unit,
    onOpenPlaylists: () -> Unit,
    onOpenAi: () -> Unit
) {
    val k = data.kpis
    val today = data.today

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .then(if (embedded) Modifier else Modifier.background(AdminHeroGradient))
            .padding(horizontal = if (embedded) 0.dp else 16.dp, vertical = if (embedded) 0.dp else 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(data.welcomeTitle, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = AdminText)
                Text(adminName.ifBlank { "Operations Center" }, fontSize = 13.sp, color = AdminMuted)
            }
            Row {
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Default.Refresh, "Refresh", tint = AdminPurpleLight)
                }
                if (!embedded) {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.Logout, "Logout", tint = AdminPurpleLight)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            TodayPill("New Users Today", today.newUsers.toString(), AdminAmber, Modifier.weight(1f))
            TodayPill("Active Today", k.activeUsersToday.toString(), AdminCyan, Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            TodayPill("Premium Users", k.premiumUsers.toString(), AdminGreen, Modifier.weight(1f))
            TodayPill("Storage Used", k.storageUsed, AdminMagenta, Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(18.dp))
        AdminSectionTitle("Catalog KPIs", "Live counts from database")
        Spacer(modifier = Modifier.height(8.dp))

        val kpiPairs = listOf(
            "Total Users" to k.totalUsers.toString(),
            "Songs" to k.songs.toString(),
            "Albums" to k.albums.toString(),
            "Artists" to k.artists.toString(),
            "Playlists" to k.playlists.toString(),
            "Podcasts" to k.podcasts.toString()
        )
        kpiPairs.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                row.forEachIndexed { i, (label, value) ->
                    AdminKpiCard(label, value, adminAccentFor(i), Modifier.weight(1f))
                }
                repeat(3 - row.size) { Spacer(modifier = Modifier.weight(1f)) }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        Spacer(modifier = Modifier.height(10.dp))
        AdminSectionTitle("Quick Actions")
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            AdminActionChip("Upload Song", Icons.Default.CloudUpload, onOpenUpload, Modifier.weight(1f))
            AdminActionChip("Create Artist", Icons.Default.Person, onOpenArtists, Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            AdminActionChip("Create Album", Icons.Default.Album, onOpenAlbums, Modifier.weight(1f))
            AdminActionChip("Playlist", Icons.Default.PlaylistAdd, onOpenPlaylists, Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(8.dp))
        AdminActionChip("AI Dashboard", Icons.Default.AutoAwesome, onOpenAi, Modifier.fillMaxWidth())

        if (data.newUsers.isNotEmpty()) {
            Spacer(modifier = Modifier.height(18.dp))
            AdminSectionTitle("New Users (7 days)", "From users.created_at")
            Spacer(modifier = Modifier.height(8.dp))
            AdminBarChartCard("Signups", data.newUsers, AdminPurpleLight)
        }

        Spacer(modifier = Modifier.height(18.dp))
        AdminSectionTitle("Live Catalog")
        Spacer(modifier = Modifier.height(8.dp))
        if (data.deviceDistribution.isNotEmpty()) {
            PanelCard("Auth Providers") {
                data.deviceDistribution.forEach { AdminMetricRow(it.name, it.value, it.delta) }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
        if (data.topGenres.isNotEmpty()) {
            PanelCard("Genres") {
                data.topGenres.forEach { AdminMetricRow(it.name, it.value, it.delta) }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
        if (data.topArtists.isNotEmpty()) {
            PanelCard("Top Artists") {
                data.topArtists.forEach { AdminMetricRow(it.name, it.value, it.delta) }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
        if (data.topSongs.isNotEmpty()) {
            PanelCard("Top Songs") {
                data.topSongs.forEach { AdminMetricRow(it.name, it.value, it.delta) }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        Spacer(modifier = Modifier.height(8.dp))
        AdminSectionTitle("Recent Activity", "Tracks, users, notifications from API")
        Spacer(modifier = Modifier.height(8.dp))
        if (data.recentActivities.isEmpty()) {
            Text("No recent activity", color = AdminMuted, fontSize = 13.sp)
        } else {
            data.recentActivities.forEach {
                AdminListCard(it.title, it.subtitle, it.timeAgo)
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
        if (data.recentUploads.isNotEmpty()) {
            Text("Recent Uploads", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = AdminMuted)
            Spacer(modifier = Modifier.height(6.dp))
            data.recentUploads.forEach {
                AdminListCard(it.title, it.subtitle, it.timeAgo, onClick = onOpenTracks)
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        val server = data.serverStatus
        PanelCard("Server Status") {
            AdminMetricRow("Status", server.status)
            AdminMetricRow("Version", server.version)
            AdminMetricRow("Maintenance", if (server.maintenanceMode) "ON" else "OFF")
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}

@Composable
private fun TodayPill(label: String, value: String, accent: androidx.compose.ui.graphics.Color, modifier: Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(AdminCard)
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Text(label, fontSize = 11.sp, color = AdminMuted)
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = accent)
    }
}

@Composable
private fun PanelCard(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AdminCard)
            .border(1.dp, AdminBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Text(title, fontWeight = FontWeight.Bold, color = AdminText)
        Spacer(modifier = Modifier.height(6.dp))
        content()
    }
}
