package com.codephrex.chirp

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun ChirpLaunchExperience(openAccountOnStart: Boolean = false) {
    var splashVisible by remember { mutableStateOf(true) }
    var progress by remember { mutableFloatStateOf(0f) }
    var phase by remember { mutableIntStateOf(0) }
    val context = LocalContext.current

    // Compose the real Home destination underneath the branded launch layer so its
    // first composition and local preference reads happen during the minimum splash.
    Box(Modifier.fillMaxSize()) {
        ChirpHomeScreen(openAccountOnStart = openAccountOnStart)
        AnimatedVisibility(visible = splashVisible, enter = fadeIn(), exit = fadeOut()) {
            ChirpSplashScreen(progress = progress, phase = phase)
        }
    }

    LaunchedEffect(Unit) {
        val start = System.nanoTime()
        runCatching {
            val preferences = context.getSharedPreferences("chirp_profile", Context.MODE_PRIVATE)
            preferences.all
            preferences.getString("saved_contacts", "[]")
        }
        val stages = listOf(
            "Waking the CHIRP signal",
            "Loading your local profile",
            "Preparing your communication workspace",
            "Bringing the interface online",
            "CHIRP is ready"
        )
        stages.forEachIndexed { index, _ ->
            phase = index
            delay(1_000)
            progress = (index + 1) / stages.size.toFloat()
        }
        val elapsedMs = (System.nanoTime() - start) / 1_000_000
        if (elapsedMs < 5_000) delay(5_000 - elapsedMs)
        splashVisible = false
    }
}

@Composable
private fun ChirpSplashScreen(progress: Float, phase: Int) {
    val phases = listOf(
        "Waking the CHIRP signal",
        "Loading your local profile",
        "Preparing your communication workspace",
        "Bringing the interface online",
        "CHIRP is ready"
    )
    Box(
        modifier = Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFF020713), Color(0xFF071A32), Color(0xFF030916)))
        ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 38.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(Modifier.weight(1f))
            Image(
                painter = painterResource(id = R.drawable.ic_chirp_launcher_foreground),
                contentDescription = "Official CHIRP liquid Orb",
                modifier = Modifier.size(224.dp)
            )
            Spacer(Modifier.height(30.dp))
            Text("CHIRP", color = Color(0xFFF5FBFF), fontSize = 38.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 7.sp)
            Text("INSTANTLY CONNECTED", color = Color(0xFF62DFFF), fontSize = 10.sp, letterSpacing = 3.sp)
            Spacer(Modifier.height(42.dp))
            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier.fillMaxWidth().height(5.dp),
                color = Color(0xFF42DDFB),
                trackColor = Color(0xFF193451)
            )
            Spacer(Modifier.height(14.dp))
            Text(phases.getOrElse(phase) { phases.last() }, color = Color(0xFFC2D7EA), fontSize = 13.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text("${(progress * 100).toInt()}%", color = Color(0xFF5BDDF8), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.5.sp)
            Spacer(Modifier.weight(1f))
        }
    }
}
