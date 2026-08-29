package com.sonexa.admin.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/** Spotify-for-Artists inspired Sonexa admin palette */
val AdminBg = Color(0xFF0B0B0F)
val AdminSidebar = Color(0xFF121217)
val AdminCard = Color(0xFF18181F)
val AdminCardElevated = Color(0xFF22222B)
val AdminBorder = Color(0xFF2E2E38)
val AdminInput = Color(0xFF16161D)
val AdminPurple = Color(0xFF7C3AED)
val AdminPurpleLight = Color(0xFFA78BFA)
val AdminMagenta = Color(0xFFEC4899)
val AdminPink = Color(0xFFF472B6)
val AdminCyan = Color(0xFF22D3EE)
val AdminGreen = Color(0xFF1DB954) // Spotify green accent for success
val AdminAmber = Color(0xFFFBBF24)
val AdminText = Color(0xFFFFFFFF)
val AdminMuted = Color(0xFFA1A1AA)
val AdminSubtle = Color(0xFF71717A)
val AdminDanger = Color(0xFFEF4444)

val AdminGradient = Brush.horizontalGradient(listOf(AdminPurple, AdminMagenta))
val AdminHeroGradient = Brush.verticalGradient(
    listOf(Color(0xFF1A1028), AdminBg)
)
val AdminSidebarSelected = Brush.horizontalGradient(
    listOf(AdminPurple.copy(alpha = 0.45f), AdminMagenta.copy(alpha = 0.25f))
)

private val AdminColors = darkColorScheme(
    primary = AdminPurple,
    secondary = AdminMagenta,
    background = AdminBg,
    surface = AdminCard,
    onPrimary = Color.White,
    onBackground = AdminText,
    onSurface = AdminText
)

@Composable
fun SonexaAdminTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = AdminColors, content = content)
}
