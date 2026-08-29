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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sonexa.admin.ui.components.SpotifyPrimaryButton
import com.sonexa.admin.ui.theme.AdminBg
import com.sonexa.admin.ui.theme.AdminBorder
import com.sonexa.admin.ui.theme.AdminCard
import com.sonexa.admin.ui.theme.AdminDanger
import com.sonexa.admin.ui.theme.AdminGradient
import com.sonexa.admin.ui.theme.AdminHeroGradient
import com.sonexa.admin.ui.theme.AdminMuted
import com.sonexa.admin.ui.theme.AdminPurpleLight
import com.sonexa.admin.ui.theme.AdminText
import com.sonexa.admin.ui.viewmodel.AdminAuthViewModel

@Composable
fun AdminLoginScreen(
    onLoggedIn: () -> Unit,
    viewModel: AdminAuthViewModel = viewModel()
) {
    var email by remember { mutableStateOf("admin@sonexa.ai") }
    var password by remember { mutableStateOf("Admin@123") }
    val busy by viewModel.busy.collectAsState()
    val error by viewModel.error.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminHeroGradient)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(AdminCard)
                .border(1.dp, AdminBorder, RoundedCornerShape(20.dp))
                .padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(AdminGradient),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.GraphicEq, null, tint = Color.White, modifier = Modifier.size(22.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("SONEXA", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = AdminText)
                    Text("Sound Beyond", fontSize = 12.sp, color = AdminMuted)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Admin Console", fontSize = 14.sp, color = AdminPurpleLight, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it; viewModel.clearError() },
                label = { Text("Admin email") },
                leadingIcon = { Icon(Icons.Default.MailOutline, null, tint = AdminPurpleLight) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                colors = loginFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it; viewModel.clearError() },
                label = { Text("Password") },
                leadingIcon = { Icon(Icons.Default.Lock, null, tint = AdminPurpleLight) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                colors = loginFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            if (!error.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(error!!, color = AdminDanger, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(20.dp))
            if (busy) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AdminPurpleLight)
                }
            } else {
                SpotifyPrimaryButton(
                    text = "Sign in",
                    onClick = {
                        viewModel.login(email.trim(), password) { onLoggedIn() }
                    }
                )
            }
        }
    }
}

@Composable
private fun loginFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = AdminText,
    unfocusedTextColor = AdminText,
    focusedBorderColor = AdminPurpleLight,
    unfocusedBorderColor = AdminBorder,
    focusedLabelColor = AdminPurpleLight,
    unfocusedLabelColor = AdminMuted,
    cursorColor = AdminPurpleLight,
    focusedContainerColor = AdminBg,
    unfocusedContainerColor = AdminBg
)
