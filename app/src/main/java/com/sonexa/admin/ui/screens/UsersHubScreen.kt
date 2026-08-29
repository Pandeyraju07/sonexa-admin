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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sonexa.admin.data.model.OpsUserDto
import com.sonexa.admin.ui.components.AdminKpiCard
import com.sonexa.admin.ui.components.AdminListCard
import com.sonexa.admin.ui.components.AdminMetricRow
import com.sonexa.admin.ui.components.AdminSectionTitle
import com.sonexa.admin.ui.components.adminFieldColors
import com.sonexa.admin.ui.theme.AdminBg
import com.sonexa.admin.ui.theme.AdminDanger
import com.sonexa.admin.ui.theme.AdminGreen
import com.sonexa.admin.ui.theme.AdminMuted
import com.sonexa.admin.ui.theme.AdminPurpleLight
import com.sonexa.admin.ui.theme.AdminText
import com.sonexa.admin.ui.viewmodel.AdminOpsExtrasViewModel
import com.sonexa.admin.ui.viewmodel.AdminUsersViewModel
import com.sonexa.admin.ui.viewmodel.UiState
import androidx.compose.ui.unit.sp

@Composable
fun UsersHubScreen(
    embedded: Boolean = false,
    initialSection: String = "Users",
    usersVm: AdminUsersViewModel = viewModel(),
    opsVm: AdminOpsExtrasViewModel = viewModel()
) {
    val context = LocalContext.current
    var section by remember { mutableStateOf(initialSection) }
    val usersState by usersVm.users.collectAsState()
    val message by usersVm.message.collectAsState()
    val opsMessage by opsVm.message.collectAsState()
    val subs by opsVm.subs.collectAsState()
    val moderation by opsVm.moderation.collectAsState()
    var query by remember { mutableStateOf("") }

    LaunchedEffect(message) {
        if (!message.isNullOrBlank()) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            usersVm.clearMessage()
        }
    }
    LaunchedEffect(opsMessage) {
        if (!opsMessage.isNullOrBlank()) {
            Toast.makeText(context, opsMessage, Toast.LENGTH_SHORT).show()
            opsVm.clearMessage()
        }
    }
    LaunchedEffect(section) {
        when (section) {
            "Premium" -> opsVm.loadSubs()
            "Reports" -> opsVm.loadModeration()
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
            Text(
                "Users",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AdminText
            )
        }
        Text(
            when {
                !embedded -> "Search • Premium • Reports • Devices"
                initialSection == "Premium" -> "Subscriptions • Premium plans • Revenue"
                initialSection == "Notify" -> "Broadcasts • Push campaigns"
                else -> "Users • Search • Reports"
            },
            fontSize = 12.sp,
            color = AdminMuted
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
            listOf("Users", "Premium", "Reports", "Notify").forEach { tab ->
                TextButton(onClick = { section = tab }) {
                    Text(tab, color = if (section == tab) AdminPurpleLight else AdminMuted)
                }
            }
        }

        when (section) {
            "Users" -> {
                OutlinedTextField(
                    value = query,
                    onValueChange = {
                        query = it
                        usersVm.search(it)
                    },
                    label = { Text("Search users") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = adminFieldColors()
                )
                Spacer(modifier = Modifier.height(10.dp))
                when (val s = usersState) {
                    is UiState.Loading -> Text("Loading…", color = AdminMuted)
                    is UiState.Error -> Text(s.message, color = AdminMuted)
                    is UiState.Ready -> LazyColumn(
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(s.data) { user -> UserRow(user, usersVm) }
                    }
                }
            }
            "Premium" -> Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                when (val s = subs) {
                    is UiState.Loading -> Text("Loading…", color = AdminMuted)
                    is UiState.Error -> Text(s.message, color = AdminMuted)
                    is UiState.Ready -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            AdminKpiCard("Premium", s.data.renewals.toString(), AdminGreen, Modifier.weight(1f))
                            AdminKpiCard("Plans", s.data.plans.size.toString(), AdminPurpleLight, Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Live premium flags from users table (no payment gateway).", color = AdminMuted, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        AdminSectionTitle("Users")
                        s.data.plans.forEach { AdminMetricRow(it.name, it.value, it.delta) }
                        if (s.data.coupons.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            AdminSectionTitle("Coupons")
                            s.data.coupons.forEach { AdminListCard(it.name, it.value, it.delta) }
                        }
                    }
                }
            }
            "Reports" -> Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                when (val s = moderation) {
                    is UiState.Loading -> Text("Loading…", color = AdminMuted)
                    is UiState.Error -> Text(s.message, color = AdminMuted)
                    is UiState.Ready -> {
                        val empty = s.data.reportedSongs.isEmpty()
                                && s.data.copyrightClaims.isEmpty()
                                && s.data.reportedComments.isEmpty()
                                && s.data.reportedPlaylists.isEmpty()
                        if (empty) {
                            Text("No moderation reports in database yet.", color = AdminMuted)
                        } else {
                            AdminSectionTitle("Reported Songs")
                            s.data.reportedSongs.forEach { AdminListCard(it.title, it.subtitle, it.timeAgo) }
                            Spacer(modifier = Modifier.height(10.dp))
                            AdminSectionTitle("Copyright Claims")
                            s.data.copyrightClaims.forEach { AdminListCard(it.title, it.subtitle, it.timeAgo, AdminDanger) }
                            Spacer(modifier = Modifier.height(10.dp))
                            AdminSectionTitle("Other Reports")
                            s.data.reportedComments.forEach { AdminListCard(it.title, it.subtitle, it.timeAgo) }
                            s.data.reportedPlaylists.forEach { AdminListCard(it.title, it.subtitle, it.timeAgo) }
                        }
                    }
                }
            }
            "Notify" -> NotifyPanel(opsVm)
        }
    }
}

@Composable
private fun UserRow(user: OpsUserDto, vm: AdminUsersViewModel) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    ) {
        AdminListCard(
            title = user.name.ifBlank { user.email },
            subtitle = "${user.email} • ${user.role} • ${user.provider} • ${user.createdAt}",
            trailing = buildString {
                if (user.premium) append("PREMIUM ")
                append(if (user.enabled) "ACTIVE" else "SUSPENDED")
            }
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Premium", color = AdminMuted, fontSize = 12.sp)
                Switch(checked = user.premium, onCheckedChange = { vm.setPremium(user, it) })
            }
            TextButton(onClick = { vm.setEnabled(user, !user.enabled) }) {
                Text(if (user.enabled) "Suspend" else "Enable", color = AdminPurpleLight)
            }
            if (!user.role.equals("ADMIN", true)) {
                TextButton(onClick = { vm.delete(user) }) {
                    Text("Delete", color = AdminDanger)
                }
            }
        }
    }
}

@Composable
private fun NotifyPanel(opsVm: AdminOpsExtrasViewModel) {
    var audience by remember { mutableStateOf("everyone") }
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
        AdminSectionTitle("Notification Center", "Everyone • Premium • Specific users")
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
            listOf("everyone", "premium", "specific").forEach { a ->
                TextButton(onClick = { audience = a }) {
                    Text(a.replaceFirstChar { it.uppercase() }, color = if (audience == a) AdminPurpleLight else AdminMuted)
                }
            }
        }
        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth(), colors = adminFieldColors())
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Message") }, modifier = Modifier.fillMaxWidth(), colors = adminFieldColors())
        if (audience == "specific") {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Target email") }, modifier = Modifier.fillMaxWidth(), colors = adminFieldColors())
        }
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = {
            opsVm.broadcast(audience, title, message, email.ifBlank { null })
            title = ""
            message = ""
        }) { Text("Send Notification", color = AdminPurpleLight) }
    }
}
