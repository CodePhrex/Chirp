package com.codephrex.chirp

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class UserBarDestination(val title: String, val subtitle: String, val icon: String)

val userBarDestinations = listOf(
    UserBarDestination("Profile", "Identity, avatar and country flags", "◉"),
    UserBarDestination("Sign in / Sign out", "Account access and active sessions", "⇥"),
    UserBarDestination("User preferences", "Presence, notifications, privacy and audio", "☷"),
    UserBarDestination("Settings", "App behavior, permissions and accessibility", "⚙"),
    UserBarDestination("Subscriptions", "Free, Plus and Pro membership", "✦"),
    UserBarDestination("Add-on library", "Themes, emoji, extensions and premium extras", "▦")
)

@Composable
fun ChirpUserBarMenu(
    nationalityFlag: String?,
    onDestination: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        Surface(
            color = Color(0xFF111B2B),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.clickable { expanded = true }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("●", color = Color(0xFF65DDF2))
                Column {
                    Text("MY CHIRP", color = Color(0xFFF5F7FA), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                    Text(
                        nationalityFlag ?: "Account & more  ▾",
                        color = Color(0xFF65DDF2),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                Text("⌄", color = Color(0xFF94A3B8))
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            userBarDestinations.forEach { destination ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text("${destination.icon}  ${destination.title}", fontWeight = FontWeight.SemiBold)
                            Text(destination.subtitle, style = MaterialTheme.typography.labelSmall, color = Color(0xFF8294AD))
                        }
                    },
                    onClick = {
                        expanded = false
                        onDestination(destination.title)
                    }
                )
            }
        }
    }
}

@Composable
fun ChirpUserBarDestinationScreen(destination: String, onBack: () -> Unit) {
    val accent = Color(0xFF65DDF2)
    Column(
        modifier = Modifier.fillMaxWidth().padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TextButton(onClick = onBack) { Text("‹  Back to CHIRP") }
        Text(destination, color = Color(0xFFF5F7FA), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        when (destination) {
            "Contacts" -> {
                HubCard("Your contacts", "Manage people you connect with, view their profile photos and select a contact to become the Orb's visual focus.")
                HubCard("Orb contact portrait", "Choose a contact photo on the Home screen. The portrait is clipped into the Orb's inner energy chamber and moves with its breathing animation.")
                HubNote("Contact discovery, invitations, synced contact lists and live contact presence will be connected to the account backend in a later implementation phase.")
            }
            "Sign in / Sign out" -> {
                HubCard("Your CHIRP account", "Authentication and secure session management will appear here.")
                HubCard("Sign in", "Connect with email, Google, Facebook or Telegram when the authentication service is integrated.")
                HubCard("Sign out", "Revoke this device session and securely clear account credentials after sign-in is implemented.")
                HubNote("Account actions are not active in this prototype. No simulated sign-in or sign-out is performed.")
            }
            "User preferences" -> {
                HubCard("Presence", "Choose available, busy, do-not-disturb or invisible status.")
                HubCard("Notifications", "Manage Signature Chirps, messages, channel activity and regional Chirp Blast alerts.")
                HubCard("Privacy", "Control profile visibility, discoverability, blocks and location-based region suggestions.")
                HubCard("Audio", "Configure microphone, speaker, Bluetooth routing and push-to-talk behavior.")
            }
            "Settings" -> {
                HubCard("Appearance & accessibility", "Theme, text size, reduced motion and accessible controls.")
                HubCard("Permissions", "Review microphone, notifications and optional approximate-location permissions.")
                HubCard("Security", "Trusted devices, linked sign-in providers and session controls.")
                HubCard("Support", "Help center, report a problem, community guidelines and app information.")
            }
            "Subscriptions" -> {
                HubCard("Free", "Core CHIRP communication and essential profile features.")
                HubCard("Plus", "Expanded profile customization, curated animated emoji and additional premium options.")
                HubCard("Pro", "Advanced profile creation, custom animated emoji tools and expanded creator/broadcast features.")
                HubNote("Plan pricing, exact limits and purchase/restore actions will be enabled after Google Play Billing and server-side entitlement verification are connected.")
            }
            "Add-on library" -> {
                HubCard("Visual themes", "Premium Orb-adjacent interface themes and accent treatments. Orb identity remains protected.")
                HubCard("Animated emoji", "Curated reaction packs, with advanced custom creation planned for Pro.")
                HubCard("Profile studio", "Premium profile layouts, covers, badges and decorative treatments.")
                HubCard("Audio packs", "Optional notification tones and original CHIRP sound packs.")
                HubCard("Creator & broadcast tools", "Optional enhancements for eligible channels and live broadcasters.")
                HubNote("The library is a catalog preview. Install, purchase, entitlement checks and add-on delivery require backend and billing integration.")
            }
            else -> HubCard("Profile", "Open profile editing to manage your display name, avatar, bio and country flags.")
        }
    }
}

@Composable
private fun HubCard(title: String, description: String) {
    Surface(color = Color(0xFF111B2B), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, color = Color(0xFFF5F7FA), fontWeight = FontWeight.SemiBold)
            Text(description, color = Color(0xFF94A3B8), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun HubNote(message: String) {
    Spacer(Modifier.height(2.dp))
    Text(message, color = Color(0xFF8294AD), style = MaterialTheme.typography.bodySmall)
}


@Composable
fun ChirpTopNavigationBar(
    profilePhotoUri: String?,
    displayName: String,
    onAvatarClick: () -> Unit,
    onEditProfile: () -> Unit,
    onDestination: (String) -> Unit,
    onChangePhoto: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val avatar = remember(profilePhotoUri) {
        profilePhotoUri?.let { value ->
            runCatching {
                context.contentResolver.openInputStream(Uri.parse(value))?.use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
            }.getOrNull()
        }
    }
    Surface(
        color = Color(0xFF070F1D),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Surface(
                onClick = onAvatarClick,
                shape = CircleShape,
                color = Color(0xFF15324A),
                modifier = Modifier.size(46.dp)
            ) {
                if (avatar != null) {
                    Image(bitmap = avatar, contentDescription = "Edit profile photo", modifier = Modifier.fillMaxSize().clip(CircleShape), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(0.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = displayName.trim().firstOrNull()?.uppercase() ?: "＋",
                            color = Color(0xFF62E7FF),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text("CHIRP", color = Color(0xFFF5FBFF), fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleLarge, letterSpacing = 2.5.sp)
                Text(if (displayName.isBlank()) "YOUR VOICE. YOUR CIRCLE." else displayName, color = Color(0xFF62DFFF), style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
            Box {
                TextButton(onClick = { expanded = true }) {
                    Text("MENU  ⌄", color = Color(0xFF62E7FF), fontWeight = FontWeight.Bold)
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    val entries = listOf(
                        Triple("Edit profile", "Avatar, name, bio and identity", "Profile"),
                        Triple("Settings", "App, permissions and security", "Settings"),
                        Triple("Preferences", "Privacy, presence, notifications and audio", "User preferences"),
                        Triple("Subscription", "Membership and plan options", "Subscriptions"),
                        Triple("Store", "Themes, add-ons and premium extras", "Add-on library")
                    )
                    entries.forEach { (title, subtitle, destination) ->
                        DropdownMenuItem(
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(title, fontWeight = FontWeight.SemiBold)
                                    Text(subtitle, style = MaterialTheme.typography.labelSmall, color = Color(0xFF8294AD))
                                }
                            },
                            onClick = {
                                expanded = false
                                if (destination == "Profile") onEditProfile() else onDestination(destination)
                            }
                        )
                    }
                    androidx.compose.material3.HorizontalDivider(color = Color(0xFF26384D))
                    DropdownMenuItem(
                        text = { Text("Change profile photo") },
                        onClick = { expanded = false; onChangePhoto() }
                    )
                }
            }
        }
    }
}
