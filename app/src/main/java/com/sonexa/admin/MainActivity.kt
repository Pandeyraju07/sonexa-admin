package com.sonexa.admin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sonexa.admin.data.api.AdminRetrofitClient
import com.sonexa.admin.data.local.AdminSessionManager
import com.sonexa.admin.ui.SonexaAdminApp
import com.sonexa.admin.ui.theme.SonexaAdminTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AdminRetrofitClient.init(AdminSessionManager.getInstance(this))
        enableEdgeToEdge()
        setContent {
            SonexaAdminTheme {
                SonexaAdminApp()
            }
        }
    }
}
