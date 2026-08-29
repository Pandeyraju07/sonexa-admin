package com.sonexa.admin.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sonexa.admin.ui.theme.AdminBg
import com.sonexa.admin.ui.theme.AdminBorder
import com.sonexa.admin.ui.theme.AdminCard
import com.sonexa.admin.ui.theme.AdminCardElevated
import com.sonexa.admin.ui.theme.AdminCyan
import com.sonexa.admin.ui.theme.AdminGradient
import com.sonexa.admin.ui.theme.AdminGreen
import com.sonexa.admin.ui.theme.AdminMagenta
import com.sonexa.admin.ui.theme.AdminMuted
import com.sonexa.admin.ui.theme.AdminPurple
import com.sonexa.admin.ui.theme.AdminPurpleLight
import com.sonexa.admin.ui.theme.AdminSidebar
import com.sonexa.admin.ui.theme.AdminSidebarSelected
import com.sonexa.admin.ui.theme.AdminSubtle
import com.sonexa.admin.ui.theme.AdminText
import kotlinx.coroutines.launch

enum class AdminNavItem(
    val label: String,
    val icon: ImageVector
) {
    HOME("Home", Icons.Default.Home),
    LIBRARY("Library", Icons.Default.LibraryMusic),
    UPLOAD("Upload", Icons.Default.CloudUpload),
    ANALYTICS("Analytics", Icons.Default.Analytics),
    MONETIZATION("Monetization", Icons.Default.MonetizationOn),
    AUDIENCE("Audience", Icons.Default.People),
    CAMPAIGNS("Campaigns", Icons.Default.Campaign),
    SETTINGS("Settings", Icons.Default.Settings)
}

@Composable
fun AdminSpotifyShell(
    selected: AdminNavItem,
    adminName: String,
    adminEmail: String,
    onSelect: (AdminNavItem) -> Unit,
    onLogout: () -> Unit,
    onUpgrade: () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    fun closeDrawer() {
        scope.launch { drawerState.close() }
    }

    fun openDrawer() {
        scope.launch { drawerState.open() }
    }

    BackHandler(enabled = drawerState.isOpen) {
        closeDrawer()
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = true,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = AdminSidebar,
                modifier = Modifier.width(280.dp)
            ) {
                AdminDrawerMenu(
                    selected = selected,
                    adminName = adminName,
                    adminEmail = adminEmail,
                    onSelect = {
                        onSelect(it)
                        closeDrawer()
                    },
                    onLogout = {
                        closeDrawer()
                        onLogout()
                    },
                    onUpgrade = {
                        onUpgrade()
                        closeDrawer()
                    }
                )
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AdminBg)
        ) {
            AdminTopBar(
                title = selected.label,
                onMenuClick = { openDrawer() }
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                content = content
            )
        }
    }
}

@Composable
private fun AdminTopBar(
    title: String,
    onMenuClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AdminSidebar)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onMenuClick) {
            Icon(Icons.Default.Menu, contentDescription = "Open menu", tint = AdminText)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AdminText)
            Text("SONEXA Admin", fontSize = 11.sp, color = AdminMuted)
        }
        Box(
            modifier = Modifier
                .padding(end = 12.dp)
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(AdminGradient),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.GraphicEq, null, tint = Color.White, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun AdminDrawerMenu(
    selected: AdminNavItem,
    adminName: String,
    adminEmail: String,
    onSelect: (AdminNavItem) -> Unit,
    onLogout: () -> Unit,
    onUpgrade: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AdminGradient),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.GraphicEq, null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text("SONEXA", fontWeight = FontWeight.ExtraBold, color = AdminText, fontSize = 18.sp)
                Text("Sound Beyond", fontSize = 12.sp, color = AdminSubtle)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        AdminNavItem.entries.forEach { item ->
            val isSelected = item == selected
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isSelected) AdminSidebarSelected
                        else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                    )
                    .clickable { onSelect(item) }
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    item.icon,
                    contentDescription = item.label,
                    tint = if (isSelected) AdminPurpleLight else AdminMuted,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    item.label,
                    color = if (isSelected) AdminText else AdminMuted,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 15.sp
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
        }

        Spacer(modifier = Modifier.height(20.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(AdminCard)
                .border(1.dp, AdminBorder, RoundedCornerShape(16.dp))
                .padding(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.WorkspacePremium, null, tint = AdminMagenta, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Go Premium", fontWeight = FontWeight.Bold, color = AdminText, fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text("Unlock advanced analytics & campaigns", fontSize = 12.sp, color = AdminMuted)
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(AdminGradient)
                    .clickable(onClick = onUpgrade),
                contentAlignment = Alignment.Center
            ) {
                Text("Upgrade Now", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(AdminCardElevated)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(AdminPurple.copy(alpha = 0.35f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    (adminName.ifBlank { "A" }).take(1).uppercase(),
                    color = AdminText,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    adminName.ifBlank { "Sonexa Official" },
                    color = AdminText,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text("Admin", fontSize = 11.sp, color = AdminGreen)
                if (adminEmail.isNotBlank()) {
                    Text(adminEmail, fontSize = 10.sp, color = AdminSubtle, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Icon(
                Icons.AutoMirrored.Filled.Logout,
                contentDescription = "Logout",
                tint = AdminMuted,
                modifier = Modifier
                    .size(22.dp)
                    .clickable(onClick = onLogout)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
fun SpotifyPageHeader(title: String, subtitle: String, compact: Boolean = false) {
    Column {
        if (!compact) {
            Text(title, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = AdminText)
            Spacer(modifier = Modifier.height(4.dp))
        }
        Text(subtitle, fontSize = if (compact) 13.sp else 14.sp, color = AdminMuted)
    }
}

@Composable
fun SpotifySectionCard(
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AdminCard)
            .border(1.dp, AdminBorder, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        if (!title.isNullOrBlank()) {
            Text(title, fontWeight = FontWeight.Bold, color = AdminText, fontSize = 15.sp)
            Spacer(modifier = Modifier.height(12.dp))
        }
        content()
    }
}

@Composable
fun SpotifyPrimaryButton(
    text: String,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (enabled) AdminGradient else Brush.horizontalGradient(listOf(AdminSubtle, AdminSubtle)))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, null, tint = Color.White, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
    }
}

@Composable
fun AdminSectionTitle(title: String, subtitle: String? = null) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AdminText)
        if (!subtitle.isNullOrBlank()) {
            Text(subtitle, fontSize = 12.sp, color = AdminMuted)
        }
    }
}

@Composable
fun AdminKpiCard(
    label: String,
    value: String,
    accent: Color = AdminPurpleLight,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(AdminCard)
            .border(1.dp, AdminBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Text(value, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = accent, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, fontSize = 11.sp, color = AdminMuted, maxLines = 2)
    }
}

@Composable
fun AdminActionChip(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(AdminCardElevated)
            .border(1.dp, AdminBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(AdminGradient),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(16.dp))
        }
        Text(title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = AdminText, maxLines = 1)
    }
}

@Composable
fun AdminMetricRow(name: String, value: String, delta: String = "") {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = AdminText, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (delta.isNotBlank()) Text(delta, fontSize = 11.sp, color = AdminMuted, maxLines = 1)
        }
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AdminPurpleLight)
    }
}

@Composable
fun AdminListCard(
    title: String,
    subtitle: String,
    trailing: String = "",
    accent: Color = AdminPurpleLight,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(AdminCard)
            .border(1.dp, AdminBorder, RoundedCornerShape(14.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, color = AdminText, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, fontSize = 12.sp, color = AdminMuted, maxLines = 2)
        }
        if (trailing.isNotBlank()) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(trailing, fontSize = 11.sp, color = accent, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun AdminModuleTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AdminCard)
            .border(1.dp, AdminBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Icon(icon, null, tint = AdminPurpleLight, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.height(10.dp))
        Text(title, fontWeight = FontWeight.Bold, color = AdminText)
        Text(subtitle, fontSize = 12.sp, color = AdminMuted)
    }
}

@Composable
fun AdminBarChartCard(
    title: String,
    points: List<com.sonexa.admin.data.model.ChartPointDto>,
    barColor: Color = AdminMagenta,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(AdminCard)
            .border(1.dp, AdminBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AdminText)
        Spacer(modifier = Modifier.height(12.dp))
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxWidth().height(90.dp)) {
            if (points.isEmpty()) return@Canvas
            val max = points.maxOf { it.value }.coerceAtLeast(1.0)
            val gap = 8.dp.toPx()
            val barW = ((size.width - gap * (points.size + 1)) / points.size).coerceAtLeast(8f)
            points.forEachIndexed { i, p ->
                val h = ((p.value / max) * size.height * 0.9f).toFloat()
                val x = gap + i * (barW + gap)
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(barColor, barColor.copy(alpha = 0.35f))),
                    topLeft = androidx.compose.ui.geometry.Offset(x, size.height - h),
                    size = androidx.compose.ui.geometry.Size(barW, h),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f)
                )
            }
        }
    }
}

fun adminAccentFor(index: Int): Color = when (index % 5) {
    0 -> AdminPurpleLight
    1 -> AdminMagenta
    2 -> AdminCyan
    3 -> AdminGreen
    else -> Color(0xFFFBBF24)
}

@Composable
fun adminFieldColors() = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
    focusedTextColor = AdminText,
    unfocusedTextColor = AdminText,
    focusedBorderColor = AdminPurpleLight,
    unfocusedBorderColor = AdminBorder,
    focusedLabelColor = AdminPurpleLight,
    unfocusedLabelColor = AdminMuted,
    cursorColor = AdminPurpleLight,
    focusedContainerColor = AdminCard,
    unfocusedContainerColor = AdminCard
)
