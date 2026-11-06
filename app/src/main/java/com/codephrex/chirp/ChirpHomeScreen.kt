package com.codephrex.chirp

import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.codephrex.chirp.orb.ChirpOrb
import com.codephrex.chirp.orb.OrbState
import com.codephrex.chirp.profile.ChirpCountry
import com.codephrex.chirp.profile.ChirpProfileFlagsScreen
import com.codephrex.chirp.profile.chirpCountries

@Composable
fun ChirpHomeScreen() {
    val context = LocalContext.current
    val systemAnimationsOff = remember {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        }.getOrDefault(false)
    }
    var reduceMotion by remember { mutableStateOf(systemAnimationsOff) }
    var selectedState by remember { mutableStateOf(OrbState.IDLE) }
    var promptExpanded by remember { mutableStateOf(false) }
    val profilePrefs = remember { context.getSharedPreferences("chirp_profile", android.content.Context.MODE_PRIVATE) }
    var showProfile by remember { mutableStateOf(false) }
    var nationality by remember {
        mutableStateOf(profilePrefs.getString("nationality_code", null)?.let { code ->
            chirpCountries.firstOrNull { it.code == code }
        })
    }
    var homeCountry by remember {
        mutableStateOf(profilePrefs.getString("home_country_code", null)?.let { code ->
            chirpCountries.firstOrNull { it.code == code }
        })
    }
    var showNationality by remember { mutableStateOf(profilePrefs.getBoolean("show_nationality", true)) }
    var showHomeCountry by remember { mutableStateOf(profilePrefs.getBoolean("show_home_country", true)) }

    if (showProfile) {
        Column(
            modifier = Modifier.fillMaxSize()
                .background(Color(0xFF080E19))
                .verticalScroll(rememberScrollState())
        ) {
            ChirpProfileFlagsScreen(
                nationality = nationality,
                homeCountry = homeCountry,
                showNationality = showNationality,
                showHomeCountry = showHomeCountry,
                onNationalityChange = {
                    nationality = it
                    profilePrefs.edit().putString("nationality_code", it?.code).apply()
                },
                onHomeCountryChange = {
                    homeCountry = it
                    profilePrefs.edit().putString("home_country_code", it?.code).apply()
                },
                onShowNationalityChange = {
                    showNationality = it
                    profilePrefs.edit().putBoolean("show_nationality", it).apply()
                },
                onShowHomeCountryChange = {
                    showHomeCountry = it
                    profilePrefs.edit().putBoolean("show_home_country", it).apply()
                },
                onBack = { showProfile = false }
            )
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0B1526), Color(0xFF080E19), Color(0xFF060B13))
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    "CHIRP",
                    color = Color(0xFFF5F7FA),
                    fontSize = 25.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 3.sp
                )
                Text(
                    "INSTANTLY CONNECTED",
                    color = Color(0xFF8294AD),
                    fontSize = 9.sp,
                    letterSpacing = 2.sp
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Row(
                    modifier = Modifier.clickable { showProfile = true }.padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Text("●", color = Color(0xFF65DDF2), fontSize = 17.sp)
                    Column(horizontalAlignment = Alignment.End) {
                        Text("MY PROFILE", color = Color(0xFFF5F7FA), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(
                            listOfNotNull(
                                nationality?.takeIf { showNationality }?.flag,
                                homeCountry?.takeIf { showHomeCountry }?.flag
                            ).joinToString("  ").ifBlank { "Set your flags" },
                            color = Color(0xFF65DDF2),
                            fontSize = 14.sp
                        )
                    }
                }
                Text(
                    "EDIT PROFILE",
                    modifier = Modifier.clickable { showProfile = true }.padding(4.dp),
                    color = Color(0xFF8294AD),
                    fontSize = 8.sp,
                    letterSpacing = 1.sp
                )
            }
        }

        Spacer(Modifier.height(34.dp))
        Text(
            "Your voice.\\nYour circle.",
            color = Color(0xFFF5F7FA),
            fontSize = 31.sp,
            lineHeight = 37.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Communication, at a glance.",
            color = Color(0xFF94A3B8),
            fontSize = 14.sp
        )

        Spacer(Modifier.height(22.dp))
        ChirpOrb(
            state = selectedState,
            reduceMotion = reduceMotion,
            diameter = 236.dp,
            onClick = { promptExpanded = !promptExpanded }
        )

        Text(
            selectedState.title,
            color = selectedState.color,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            selectedState.prompt,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
            color = Color(0xFFB4C0D0),
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )

        if (promptExpanded) {
            Spacer(Modifier.height(12.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF14243A),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "CHIRP STATUS PROMPT",
                        color = Color(0xFF65DDF2),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(selectedState.description, color = Color(0xFFF5F7FA), fontSize = 14.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(selectedState.prompt, color = Color(0xFFB4C0D0), fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Tap the orb again to collapse this prompt.",
                        color = Color(0xFF8294AD),
                        fontSize = 10.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        Text(
            "PREVIEW COMMUNICATION STATES",
            modifier = Modifier.fillMaxWidth(),
            color = Color(0xFF71839C),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OrbState.demoStates.forEach { state ->
                AssistChip(
                    onClick = { selectedState = state },
                    label = { Text(state.title.replace(" · Demo", "")) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = if (selectedState == state) Color(0xFF173A54) else Color(0xFF111B2B),
                        labelColor = if (selectedState == state) Color(0xFF65DDF2) else Color(0xFFD4DCE7)
                    )
                )
            }
        }

        Spacer(Modifier.height(18.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color(0xFF101A29),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    "Motion & accessibility",
                    color = Color(0xFFF5F7FA),
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Reduce orb motion", color = Color(0xFFE0E7F0), fontSize = 13.sp)
                        Text(
                            "Use a calmer, static visual treatment.",
                            color = Color(0xFF8294AD),
                            fontSize = 11.sp
                        )
                    }
                    Switch(checked = reduceMotion, onCheckedChange = { reduceMotion = it })
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Text(
            "Visual prototype only · No microphone or live audio is active",
            modifier = Modifier.fillMaxWidth(),
            color = Color(0xFF74849A),
            fontSize = 10.sp,
            textAlign = TextAlign.Center
        )
    }
}
