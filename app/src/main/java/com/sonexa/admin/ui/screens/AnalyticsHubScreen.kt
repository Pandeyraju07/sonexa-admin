package com.sonexa.admin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sonexa.admin.ui.components.AdminBarChartCard
import com.sonexa.admin.ui.components.AdminKpiCard
import com.sonexa.admin.ui.components.AdminListCard
import com.sonexa.admin.ui.components.AdminMetricRow
import com.sonexa.admin.ui.components.AdminSectionTitle
import com.sonexa.admin.ui.components.adminAccentFor
import com.sonexa.admin.ui.theme.AdminBg
import com.sonexa.admin.ui.theme.AdminCyan
import com.sonexa.admin.ui.theme.AdminGreen
import com.sonexa.admin.ui.theme.AdminMagenta
import com.sonexa.admin.ui.theme.AdminMuted
import com.sonexa.admin.ui.theme.AdminPurpleLight
import com.sonexa.admin.ui.theme.AdminText
import com.sonexa.admin.ui.viewmodel.AdminOpsExtrasViewModel
import com.sonexa.admin.ui.viewmodel.UiState
import androidx.compose.ui.unit.sp

@Composable
fun AnalyticsHubScreen(
    embedded: Boolean = false,
    initialTab: String = "Streams",
    viewModel: AdminOpsExtrasViewModel = viewModel()
) {
    var tab by remember { mutableStateOf(initialTab) }
    val analytics by viewModel.analytics.collectAsState()
    val ai by viewModel.ai.collectAsState()
    val storage by viewModel.storage.collectAsState()
    val search by viewModel.search.collectAsState()
    val recs by viewModel.recs.collectAsState()
    val subs by viewModel.subs.collectAsState()

    LaunchedEffect(tab) {
        when (tab) {
            "Streams" -> viewModel.loadAnalytics()
            "AI" -> viewModel.loadAi()
            "Storage" -> viewModel.loadStorage()
            "Search" -> viewModel.loadSearch()
            "Reco" -> viewModel.loadRecs()
            "Revenue" -> viewModel.loadSubs()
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
            Text("Analytics", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = AdminText)
        }
        Text("Streams • Revenue • Search • AI • Storage • Recommendations", fontSize = 12.sp, color = AdminMuted)
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
            listOf("Streams", "Revenue", "Search", "AI", "Storage", "Reco").forEach { t ->
                TextButton(onClick = { tab = t }) {
                    Text(t, color = if (tab == t) AdminPurpleLight else AdminMuted)
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            when (tab) {
                "Streams" -> when (val s = analytics) {
                    is UiState.Loading -> Text("Loading…", color = AdminMuted)
                    is UiState.Error -> Text(s.message, color = AdminMuted)
                    is UiState.Ready -> {
                        AdminKpiCard("Total Plays (from tracks)", s.data.totalStreams.toString(), AdminCyan, Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(12.dp))
                        if (s.data.streamsTrend.isNotEmpty()) {
                            AdminBarChartCard("New Users (7 days)", s.data.streamsTrend, AdminPurpleLight)
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                        AdminSectionTitle("Most Played Songs", "From track.playsCount")
                        if (s.data.mostSearched.isEmpty()) Text("No tracks yet", color = AdminMuted)
                        else s.data.mostSearched.forEach { AdminMetricRow(it.name, it.value, it.delta) }
                        Spacer(modifier = Modifier.height(8.dp))
                        AdminSectionTitle("Top Artists", "From artist.followersCount")
                        if (s.data.mostPlayedArtists.isEmpty()) Text("No artists yet", color = AdminMuted)
                        else s.data.mostPlayedArtists.forEach { AdminMetricRow(it.name, it.value, it.delta) }
                        Spacer(modifier = Modifier.height(8.dp))
                        AdminSectionTitle("Auth Providers", "From users.provider")
                        if (s.data.deviceAnalytics.isEmpty()) Text("No users yet", color = AdminMuted)
                        else s.data.deviceAnalytics.forEach { AdminMetricRow(it.name, it.value, it.delta) }
                    }
                }
                "Revenue" -> when (val s = subs) {
                    is UiState.Loading -> Text("Loading…", color = AdminMuted)
                    is UiState.Error -> Text(s.message, color = AdminMuted)
                    is UiState.Ready -> {
                        AdminKpiCard("Premium users", s.data.renewals.toString(), AdminGreen, Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Billing ledger not connected — showing DB premium flags only.", color = AdminMuted, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        s.data.plans.forEach { AdminListCard(it.name, it.delta, it.value) }
                    }
                }
                "Search" -> when (val s = search) {
                    is UiState.Loading -> Text("Loading…", color = AdminMuted)
                    is UiState.Error -> Text(s.message, color = AdminMuted)
                    is UiState.Ready -> {
                        if (s.data.trendingSearches.isEmpty() && s.data.blockedKeywords.isEmpty() && s.data.searchAnalytics.isEmpty()) {
                            Text("No search analytics table yet — empty from API.", color = AdminMuted)
                        } else {
                            AdminSectionTitle("Trending Searches")
                            s.data.trendingSearches.forEach { AdminListCard(it, "Trending query", "HOT") }
                            AdminSectionTitle("Blocked Keywords")
                            s.data.blockedKeywords.forEach { AdminListCard(it, "Blocked", "BLOCK") }
                            AdminSectionTitle("Search Analytics")
                            s.data.searchAnalytics.forEach { AdminMetricRow(it.name, it.value, it.delta) }
                        }
                    }
                }
                "AI" -> when (val s = ai) {
                    is UiState.Loading -> Text("Loading…", color = AdminMuted)
                    is UiState.Error -> Text(s.message, color = AdminMuted)
                    is UiState.Ready -> {
                        Text("AI event logging is not stored yet. Values are live zeros from API.", color = AdminMuted, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            AdminKpiCard("Chat", s.data.conversations.toString(), AdminPurpleLight, Modifier.weight(1f))
                            AdminKpiCard("DJ", s.data.djRequests.toString(), AdminMagenta, Modifier.weight(1f))
                            AdminKpiCard("Mood", s.data.moodDetections.toString(), AdminCyan, Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            AdminKpiCard("Playlists", s.data.playlistGenerations.toString(), AdminGreen, Modifier.weight(1f))
                            AdminKpiCard("Voice", s.data.voiceCommands.toString(), adminAccentFor(4), Modifier.weight(1f))
                            AdminKpiCard("Failed", s.data.failedRequests.toString(), AdminMagenta, Modifier.weight(1f))
                        }
                        if (s.data.recentRequests.isEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("No AI activity rows in database.", color = AdminMuted)
                        }
                    }
                }
                "Storage" -> when (val s = storage) {
                    is UiState.Loading -> Text("Loading…", color = AdminMuted)
                    is UiState.Error -> Text(s.message, color = AdminMuted)
                    is UiState.Ready -> {
                        AdminKpiCard("Audio files", s.data.uploadedAudio, AdminCyan, Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(8.dp))
                        AdminKpiCard("Cover images", s.data.images, AdminPurpleLight, Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(8.dp))
                        AdminKpiCard("Total on disk", s.data.cdnUsage, AdminGreen, Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(10.dp))
                        if (s.data.breakdown.isEmpty()) Text("Upload folder is empty.", color = AdminMuted)
                        else s.data.breakdown.forEach { AdminMetricRow(it.name, it.value, it.delta) }
                    }
                }
                "Reco" -> when (val s = recs) {
                    is UiState.Loading -> Text("Loading…", color = AdminMuted)
                    is UiState.Error -> Text(s.message, color = AdminMuted)
                    is UiState.Ready -> {
                        AdminSectionTitle("Configured Weights", s.data.trendingLogic)
                        Spacer(modifier = Modifier.height(8.dp))
                        AdminMetricRow("AI Ranking", if (s.data.aiRankingEnabled) "Enabled" else "Disabled")
                        AdminMetricRow("Mood Ranking", if (s.data.moodRankingEnabled) "Enabled" else "Disabled")
                        Spacer(modifier = Modifier.height(8.dp))
                        s.data.weights.forEach { (k, v) ->
                            AdminMetricRow(k.replaceFirstChar { it.uppercase() }, String.format("%.0f%%", v * 100))
                        }
                        if (s.data.weights.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            AdminBarChartCard(
                                "Weight Mix",
                                s.data.weights.entries.map {
                                    com.sonexa.admin.data.model.ChartPointDto(it.key.take(3).uppercase(), it.value * 100)
                                },
                                AdminPurpleLight
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
