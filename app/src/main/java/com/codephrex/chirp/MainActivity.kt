package com.codephrex.chirp

import android.os.Bundle
import android.content.Intent
import com.codephrex.chirp.auth.ChirpFacebookLoginBridge
import com.codephrex.chirp.auth.ChirpTelegramLoginBridge
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ChirpColors = darkColorScheme(
    primary = Color(0xFF45D8F2),
    secondary = Color(0xFF258CFF),
    background = Color(0xFF080E19),
    surface = Color(0xFF111B2B),
    onPrimary = Color(0xFF06111C),
    onBackground = Color(0xFFF5F7FA),
    onSurface = Color(0xFFF5F7FA)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val isTelegramCallback = intent?.data?.let {
            it.scheme == "chirp" && it.host == "auth" && it.path == "/telegram/callback"
        } == true
        setContent {
            ChirpTheme {
                ChirpHomeScreen(openAccountOnStart = isTelegramCallback)
            }
        }
        ChirpTelegramLoginBridge.handleIntent(this, intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        ChirpTelegramLoginBridge.handleIntent(this, intent)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        ChirpFacebookLoginBridge.onActivityResult(requestCode, resultCode, data)
    }
}

@Composable
private fun ChirpTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = ChirpColors, content = content)
}
