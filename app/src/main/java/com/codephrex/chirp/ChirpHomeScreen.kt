package com.codephrex.chirp

import android.provider.Settings
import com.codephrex.chirp.orb.OrbStyle
import org.json.JSONArray
import org.json.JSONObject
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Scaffold
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Podcasts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.codephrex.chirp.auth.ChirpAuthScreen
import com.codephrex.chirp.orb.ChirpOrb
import com.codephrex.chirp.orb.OrbState
import com.codephrex.chirp.profile.ChirpCountry
import com.codephrex.chirp.profile.ChirpProfileFlagsScreen
import com.codephrex.chirp.profile.chirpCountries

@Composable
fun ChirpHomeScreen(openAccountOnStart: Boolean = false) {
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
    var connectionPreviewRunning by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val profilePrefs = remember { context.getSharedPreferences("chirp_profile", android.content.Context.MODE_PRIVATE) }
    var selectedTab by remember { mutableStateOf("Home") }
    var activeUserBarDestination by remember { mutableStateOf(if (openAccountOnStart) "Sign in / Sign out" else null) }
    var nationality by remember {
        mutableStateOf(profilePrefs.getString("nationality_code", null)?.let { code ->
            chirpCountries.firstOrNull { it.code == code }
        })
    }
    var showNationality by remember { mutableStateOf(profilePrefs.getBoolean("show_nationality", true)) }
    var profileDisplayName by remember { mutableStateOf(profilePrefs.getString("profile_display_name", "") ?: "") }
    var profileBio by remember { mutableStateOf(profilePrefs.getString("profile_bio", "") ?: "") }
    var activityStatus by remember { mutableStateOf(profilePrefs.getString("activity_status", "Available") ?: "Available") }
    var mindDraft by remember { mutableStateOf("") }
    var mindUpdate by remember { mutableStateOf(profilePrefs.getString("mind_update", "") ?: "") }
    var activityPosts by remember { mutableStateOf(readChirpActivityPosts(profilePrefs.getString("activity_feed_posts", "[]"))) }
    fun readContacts(): List<ChirpContact> = runCatching {
        val array = JSONArray(profilePrefs.getString("saved_contacts", "[]") ?: "[]")
        List(array.length()) { index ->
            val item = array.getJSONObject(index)
            ChirpContact(
                id = item.getString("id"),
                name = item.getString("name"),
                photoUri = item.optString("photoUri").takeIf { it.isNotBlank() },
                orbColor = item.optLong("orbColor", 0xFF45D8F2L),
                orbSizeDp = item.optDouble("orbSizeDp", 236.0).toFloat(),
                wallpaperUri = item.optString("wallpaperUri").takeIf { it.isNotBlank() },
                orbStyleId = item.optString("orbStyleId", OrbStyle.LIQUID_DROP.id)
            )
        }
    }.getOrDefault(emptyList())
    var contacts by remember { mutableStateOf(readContacts()) }
    var selectedContactId by remember { mutableStateOf(profilePrefs.getString("selected_contact_id", null)) }
    val selectedContact = contacts.firstOrNull { it.id == selectedContactId }
    var draftPhotoUri by remember { mutableStateOf<String?>(null) }
    var editingPhotoContactId by remember { mutableStateOf<String?>(null) }
    var editingWallpaperContactId by remember { mutableStateOf<String?>(null) }
    fun persistContacts(updated: List<ChirpContact>) {
        val array = JSONArray()
        updated.forEach { contact ->
            array.put(JSONObject().put("id", contact.id).put("name", contact.name).put("photoUri", contact.photoUri ?: "").put("orbColor", contact.orbColor).put("orbSizeDp", contact.orbSizeDp.toDouble()).put("wallpaperUri", contact.wallpaperUri ?: "").put("orbStyleId", contact.orbStyleId))
        }
        profilePrefs.edit().putString("saved_contacts", array.toString()).apply()
        contacts = updated
    }
    val contactPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chosenUri = uri.toString()
            val editingId = editingPhotoContactId
            if (editingId != null) {
                persistContacts(contacts.map { contact ->
                    if (contact.id == editingId) contact.copy(photoUri = chosenUri) else contact
                })
                editingPhotoContactId = null
            } else {
                draftPhotoUri = chosenUri
            }
        }
    }

    val wallpaperPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val targetId = editingWallpaperContactId
            if (targetId != null) {
                persistContacts(contacts.map { contact ->
                    if (contact.id == targetId) contact.copy(wallpaperUri = uri.toString()) else contact
                })
            }
        }
        editingWallpaperContactId = null
    }

    if (activeUserBarDestination == "Sign in / Sign out") {
        ChirpAuthScreen(onBack = { activeUserBarDestination = null })
        return
    }

    if (activeUserBarDestination != null) {
        ChirpUserBarDestinationScreen(
            destination = activeUserBarDestination!!,
            onBack = { activeUserBarDestination = null }
        )
        return
    }

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF050B16), contentColor = Color(0xFF5BDDF8)) {
                NavigationBarItem(
                    selected = selectedTab == "Home",
                    onClick = { selectedTab = "Home" },
                    icon = { ChirpNavGlyph("home", selectedTab == "Home") },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = selectedTab == "Chirp",
                    onClick = { selectedTab = "Chirp" },
                    icon = { ChirpNavGlyph("chirp", selectedTab == "Chirp") },
                    label = { Text("Chirp") }
                )
                NavigationBarItem(
                    selected = selectedTab == "Recent",
                    onClick = { selectedTab = "Recent" },
                    icon = { ChirpNavGlyph("recent", selectedTab == "Recent") },
                    label = { Text("Recent") }
                )
                NavigationBarItem(
                    selected = selectedTab == "Channels",
                    onClick = { selectedTab = "Channels" },
                    icon = { ChirpNavGlyph("channels", selectedTab == "Channels") },
                    label = { Text("Channels") }
                )
            }
        }
    ) { innerPadding ->
        Box(Modifier.fillMaxSize().padding(innerPadding)) {
            if (selectedTab == "Chirp") {
                Column(
                    Modifier.fillMaxSize().background(Color(0xFF080E19)).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("CHIRP", color = Color(0xFF65DDF2), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 4.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Voice communication", color = Color(0xFFF5F7FA), fontSize = 18.sp)
                    Text("Your push-to-talk experience will live here.", color = Color(0xFF94A3B8), fontSize = 13.sp)
                }
            } else if (selectedTab == "Recent") {
                Column(
                    Modifier.fillMaxSize().background(Color(0xFF080E19)).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("RECENT", color = Color(0xFF65DDF2), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("Recent calls and voice activity will appear here.", color = Color(0xFF94A3B8), textAlign = TextAlign.Center)
                }
            } else if (selectedTab == "Channels") {
                Column(
                    Modifier.fillMaxSize().background(Color(0xFF080E19)).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("CHANNELS", color = Color(0xFF65DDF2), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("Your channels and channel discovery will appear here.", color = Color(0xFF94A3B8), textAlign = TextAlign.Center)
                }
            } else if (selectedTab == "Contacts") {
                ChirpContactsScreen(
                    contacts = contacts,
                    selectedContactId = selectedContactId,
                    draftPhotoSelected = draftPhotoUri != null,
                    onAddContact = { name ->
                        val newContact = ChirpContact(
                            id = java.util.UUID.randomUUID().toString(),
                            name = name,
                            photoUri = draftPhotoUri
                        )
                        persistContacts(contacts + newContact)
                        selectedContactId = newContact.id
                        profilePrefs.edit().putString("selected_contact_id", newContact.id).apply()
                        draftPhotoUri = null
                    },
                    onChooseNewPhoto = {
                        editingPhotoContactId = null
                        contactPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onChangePhoto = { id ->
                        editingPhotoContactId = id
                        contactPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onClearPhoto = { id ->
                        persistContacts(contacts.map { contact -> if (contact.id == id) contact.copy(photoUri = null) else contact })
                    },
                    onOrbColorChange = { id, color ->
                        persistContacts(contacts.map { contact -> if (contact.id == id) contact.copy(orbColor = color) else contact })
                    },
                    onOrbSizeChange = { id, size ->
                        persistContacts(contacts.map { contact -> if (contact.id == id) contact.copy(orbSizeDp = size) else contact })
                    },
                    onOrbStyleChange = { id, styleId ->
                        persistContacts(contacts.map { contact -> if (contact.id == id) contact.copy(orbStyleId = OrbStyle.fromId(styleId).id) else contact })
                    },
                    onChangeWallpaper = { id ->
                        editingWallpaperContactId = id
                        wallpaperPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onClearWallpaper = { id ->
                        persistContacts(contacts.map { contact -> if (contact.id == id) contact.copy(wallpaperUri = null) else contact })
                    },
                    onSelectForOrb = { id ->
                        selectedContactId = id
                        profilePrefs.edit().putString("selected_contact_id", id).apply()
                        selectedTab = "Home"
                    },
                    onRemoveContact = { id ->
                        val updated = contacts.filterNot { it.id == id }
                        persistContacts(updated)
                        if (selectedContactId == id) {
                            selectedContactId = updated.firstOrNull()?.id
                            profilePrefs.edit().putString("selected_contact_id", selectedContactId).apply()
                        }
                    }
                )
            } else if (selectedTab == "Profile") {
        Column(
            modifier = Modifier.fillMaxSize()
                .background(Color(0xFF080E19))
                .verticalScroll(rememberScrollState())
        ) {
            ChirpProfileFlagsScreen(
                nationality = nationality,
                showNationality = showNationality,
                onNationalityChange = {
                    nationality = it
                    profilePrefs.edit().putString("nationality_code", it?.code).apply()
                },
                onShowNationalityChange = {
                    showNationality = it
                    profilePrefs.edit().putBoolean("show_nationality", it).apply()
                },
                displayName = profileDisplayName,
                onDisplayNameChange = {
                    profileDisplayName = it
                    profilePrefs.edit().putString("profile_display_name", it).apply()
                },
                bio = profileBio,
                onBioChange = {
                    profileBio = it
                    profilePrefs.edit().putString("profile_bio", it).apply()
                },
                activityStatus = activityStatus,
                onActivityStatusChange = {
                    activityStatus = it
                    profilePrefs.edit().putString("activity_status", it).apply()
                },
                mindDraft = mindDraft,
                onMindDraftChange = { mindDraft = it },
                mindUpdate = mindUpdate,
                onPublishMind = {
                    mindUpdate = mindDraft.trim()
                    profilePrefs.edit().putString("mind_update", mindUpdate).apply()
                    mindDraft = ""
                },
                onBack = { selectedTab = "Home" }
            )
        }
            } else {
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
        Surface(
            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFF1D5A83), RoundedCornerShape(20.dp)),
            color = Color(0xCC0A1A2D),
            shape = RoundedCornerShape(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 17.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        "CHIRP",
                        color = Color(0xFFF5FBFF),
                        fontSize = 25.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 3.5.sp
                    )
                    Text(
                        "INSTANTLY CONNECTED",
                        color = Color(0xFF62DFFF),
                        fontSize = 9.sp,
                        letterSpacing = 2.sp
                    )
                }
                ChirpUserBarMenu(
                    nationalityFlag = nationality?.takeIf { showNationality }?.flag,
                    onDestination = { destination ->
                        if (destination == "Profile") selectedTab = "Profile"
                        else activeUserBarDestination = destination
                    }
                )
            }
        }

        Spacer(Modifier.height(22.dp))
        Text(
            "Your voice.\nYour circle.",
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

        Spacer(Modifier.height(12.dp))
        Box(
            modifier = Modifier.fillMaxWidth().height(350.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "CHIRP",
                color = Color(0xFF8BC9E8).copy(alpha = 0.075f),
                fontSize = 58.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 10.sp,
                maxLines = 1
            )
            Crossfade(
                targetState = selectedContact,
                label = "contact-orb-focus"
            ) { focused ->
                ChirpOrb(
                    state = selectedState,
                    reduceMotion = reduceMotion,
                    // Home is the CHIRP brand stage: always render the approved
                    // cobalt/cyan Liquid Drop. Per-contact styles remain selectable
                    // in contact customization, but never replace the signature mark.
                    diameter = 300.dp,
                    contactPortrait = null,
                    focusedContactName = focused?.name,
                    orbColor = Color(0xFF45D8F2),
                    style = OrbStyle.LIQUID_DROP,
                    onClick = { promptExpanded = !promptExpanded }
                )
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color(0xFF0B1B30),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("ORB CONTACT FOCUS", color = Color(0xFF65DDF2), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(selectedContact?.name ?: "No contact selected", color = Color(0xFFF5F7FA), fontSize = 13.sp)
                }
                TextButton(onClick = { selectedTab = "Contacts" }) { Text("Manage contacts") }
            }
        }

        ChirpActivityFeed(
            posts = activityPosts,
            displayName = profileDisplayName,
            onPublish = { message ->
                val post = ChirpActivityPost(
                    id = java.util.UUID.randomUUID().toString(),
                    author = profileDisplayName.ifBlank { "You" },
                    message = message,
                    createdAt = System.currentTimeMillis()
                )
                activityPosts = (listOf(post) + activityPosts).take(100)
                profilePrefs.edit().putString("activity_feed_posts", encodeChirpActivityPosts(activityPosts)).apply()
            }
        )

        Text(
            selectedState.title,
            color = selectedState.color,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(12.dp))
        Button(
            enabled = !connectionPreviewRunning,
            onClick = {
                scope.launch {
                    connectionPreviewRunning = true
                    OrbState.connectionSequence.forEach { stage ->
                        selectedState = stage
                        delay(if (stage == OrbState.COMPLETED) 1_250 else 850)
                    }
                    selectedState = OrbState.CONNECTED
                    connectionPreviewRunning = false
                }
            }
        ) {
            Text(if (connectionPreviewRunning) "Connection sequence running…" else "Preview connection sequence")
        }
        Text(
            "Visual sequence preview only · No network session is started",
            color = Color(0xFF74849A),
            fontSize = 10.sp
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
    }
}
}


@Composable
private fun ChirpNavGlyph(kind: String, selected: Boolean) {
    val ink = if (selected) Color(0xFF62E7FF) else Color(0xFF8DA7BC)
    val glow = Color(0xFF167DAA)
    Canvas(Modifier.size(27.dp)) {
        val s = size.minDimension
        val stroke = Stroke(width = s * 0.075f, cap = StrokeCap.Round)
        val cx = size.width / 2f
        val cy = size.height / 2f
        if (selected) drawCircle(glow.copy(alpha = 0.16f), radius = s * 0.48f, center = androidx.compose.ui.geometry.Offset(cx, cy))
        when (kind) {
            "home" -> {
                val p = Path().apply {
                    moveTo(s*.12f,s*.47f); lineTo(s*.5f,s*.14f); lineTo(s*.88f,s*.47f)
                    moveTo(s*.22f,s*.43f); lineTo(s*.22f,s*.86f); lineTo(s*.78f,s*.86f); lineTo(s*.78f,s*.43f)
                }
                drawPath(p, ink, style=stroke)
                drawCircle(ink, radius=s*.075f, center=androidx.compose.ui.geometry.Offset(cx, s*.57f))
                drawCircle(glow, radius=s*.13f, center=androidx.compose.ui.geometry.Offset(cx, s*.57f), style=Stroke(s*.035f))
            }
            "chirp" -> {
                drawCircle(ink, radius=s*.36f, center=androidx.compose.ui.geometry.Offset(cx,cy), style=stroke)
                val wave=Path().apply {
                    moveTo(s*.22f,cy); lineTo(s*.36f,cy); lineTo(s*.43f,s*.32f)
                    lineTo(s*.55f,s*.68f); lineTo(s*.63f,cy); lineTo(s*.78f,cy)
                }
                drawPath(wave, ink, style=Stroke(width=s*.085f, cap=StrokeCap.Round, join=androidx.compose.ui.graphics.StrokeJoin.Round))
            }
            "recent" -> {
                drawArc(ink, 38f, 300f, false, topLeft=androidx.compose.ui.geometry.Offset(s*.13f,s*.13f), size=androidx.compose.ui.geometry.Size(s*.74f,s*.74f), style=stroke)
                drawLine(ink, androidx.compose.ui.geometry.Offset(cx, s*.27f), androidx.compose.ui.geometry.Offset(cx,s*.51f), strokeWidth=s*.075f, cap=StrokeCap.Round)
                drawLine(ink, androidx.compose.ui.geometry.Offset(cx,s*.51f), androidx.compose.ui.geometry.Offset(s*.68f,s*.62f), strokeWidth=s*.075f, cap=StrokeCap.Round)
                drawCircle(ink, radius=s*.055f, center=androidx.compose.ui.geometry.Offset(s*.15f,s*.22f))
            }
            "channels" -> {
                val pts=listOf(androidx.compose.ui.geometry.Offset(s*.2f,s*.28f),androidx.compose.ui.geometry.Offset(s*.78f,s*.28f),androidx.compose.ui.geometry.Offset(s*.5f,s*.76f))
                drawLine(ink,pts[0],pts[1],strokeWidth=s*.065f,cap=StrokeCap.Round)
                drawLine(ink,pts[0],pts[2],strokeWidth=s*.065f,cap=StrokeCap.Round)
                drawLine(ink,pts[1],pts[2],strokeWidth=s*.065f,cap=StrokeCap.Round)
                pts.forEachIndexed { index, point ->
                    drawCircle(if(index==2) Color(0xFF42D8F3) else ink, radius=s*.13f, center=point)
                    drawCircle(Color(0xFF080E19), radius=s*.055f, center=point)
                }
            }
        }
    }
}
