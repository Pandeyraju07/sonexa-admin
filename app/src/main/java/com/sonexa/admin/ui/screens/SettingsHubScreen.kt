package com.sonexa.admin.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sonexa.admin.ui.components.AdminKpiCard
import com.sonexa.admin.ui.components.AdminListCard
import com.sonexa.admin.ui.components.AdminMetricRow
import com.sonexa.admin.ui.components.AdminSectionTitle
import com.sonexa.admin.ui.theme.AdminBg
import com.sonexa.admin.ui.theme.AdminDanger
import com.sonexa.admin.ui.theme.AdminGreen
import com.sonexa.admin.ui.theme.AdminMuted
import com.sonexa.admin.ui.theme.AdminPurpleLight
import com.sonexa.admin.ui.theme.AdminText
import com.sonexa.admin.ui.viewmodel.AdminOpsExtrasViewModel
import com.sonexa.admin.ui.viewmodel.UiState

@Composable
fun SettingsHubScreen(
    embedded: Boolean = false,
    viewModel: AdminOpsExtrasViewModel = viewModel()
) {
    val context = LocalContext.current
    val system by viewModel.system.collectAsState()
    val message by viewModel.message.collectAsState()

    LaunchedEffect(Unit) { viewModel.loadSystem() }
    LaunchedEffect(message) {
        if (!message.isNullOrBlank()) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            viewModel.clearMessage()
        }
    }

    Column(
        modifier = if (embedded) {
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        } else {
            Modifier
                .fillMaxSize()
                .background(AdminBg)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
        }
    ) {
        if (!embedded) {
            Text("Settings", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = AdminText)
        }
        Text("App • Security • Feature flags • Maintenance • AI providers", fontSize = 12.sp, color = AdminMuted)
        Spacer(modifier = Modifier.height(14.dp))

        when (val s = system) {
            is UiState.Loading -> Text("Loading…", color = AdminMuted)
            is UiState.Error -> Text(s.message, color = AdminMuted)
            is UiState.Ready -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    AdminKpiCard("App Version", s.data.appVersion, AdminPurpleLight, Modifier.weight(1f))
                    AdminKpiCard(
                        "Maintenance",
                        if (s.data.maintenanceMode) "ON" else "OFF",
                        if (s.data.maintenanceMode) AdminDanger else AdminGreen,
                        Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                AdminSectionTitle("Maintenance Mode")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Pause public traffic", color = AdminMuted)
                    Switch(
                        checked = s.data.maintenanceMode,
                        onCheckedChange = { viewModel.setMaintenance(it) }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                AdminSectionTitle("Feature Flags")
                s.data.featureFlags.forEach { (key, value) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(key, color = AdminText, fontWeight = FontWeight.SemiBold)
                        Switch(checked = value, onCheckedChange = { viewModel.toggleFlag(key, it) })
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                AdminSectionTitle("AI Providers")
                s.data.aiProviders.forEach { (k, v) ->
                    AdminListCard(k.uppercase(), v, "PROVIDER")
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Spacer(modifier = Modifier.height(8.dp))
                AdminSectionTitle("Storage Settings")
                s.data.storageSettings.forEach { (k, v) ->
                    AdminMetricRow(k, v.take(42))
                }

                Spacer(modifier = Modifier.height(16.dp))
                AdminSectionTitle("Security")
                AdminListCard("Admin JWT", "Role-gated /api/v1/admin/**", "SECURE")
                Spacer(modifier = Modifier.height(8.dp))
                AdminListCard("API Keys", "Configure via server env", "ENV")
                Spacer(modifier = Modifier.height(8.dp))
                AdminListCard("Notifications", "Broadcast from Users → Notify", "READY")
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}
