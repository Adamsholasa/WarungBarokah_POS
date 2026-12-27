package com.budenita.pos

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.budenita.pos.data.remote.SupabaseClientProvider
import com.budenita.pos.ui.navigation.PosNavGraph
import com.budenita.pos.ui.theme.PosWarungTheme
import io.github.jan.supabase.auth.handleDeeplinks

class MainActivity : ComponentActivity() {

    private var openPasswordRecoveryFromDeepLink by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        handleIncomingAuthDeepLink(intent)

        val appContainer = (application as PosApplication).appContainer
        setContent {
            PosWarungTheme {
                PosNavGraph(
                    appContainer = appContainer,
                    isRecoveryDeepLinkActive = openPasswordRecoveryFromDeepLink,
                    onConsumeRecoveryDeepLink = { openPasswordRecoveryFromDeepLink = false }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingAuthDeepLink(intent)
    }

    private fun handleIncomingAuthDeepLink(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme == "budenitapos" && data.host == "reset-password") {
            runCatching {
                SupabaseClientProvider.client.handleDeeplinks(intent)
                openPasswordRecoveryFromDeepLink = true
            }
        }
    }
}
