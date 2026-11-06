package com.codephrex.chirp

import android.provider.Settings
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
    var showProfile by remember { mutableStateOf(false) }
    var activeUserBarDestination by remember { mutableStateOf(if (openAccountOnStart) "Sign in / Sign out" else null) }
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
    data class ContactEntry(val id: String, val name: String, val photoUri: String?)
    fun readContacts(): List<ContactEntry> = runCatching {
        val array = JSONArray(profilePrefs.getString("saved_contacts", "[]") ?: "[]")
        List(array.length()) { index ->
            val item = array.getJSONObject(index)
            ContactEntry(item.getString("id"), item.getString("name"), item.optString("photoUri").takeIf { it.isNotBlank() })
        }
    }.getOrDefault(emptyList())
    var contacts by remember { mutableStateOf(readContacts()) }
    var selectedContactId by remember { mutableStateOf(profilePrefs.getString("selected_contact_id", null)) }
    val selectedContact = contacts.firstOrNull { it.id == selectedContactId }
    var draftContactName by remember { mutableStateOf("") }
    var draftPhotoUri by remember { mutableStateOf<String?>(null) }
    var editingPhotoContactId by remember { mutableStateOf<String?>(null) }
    fun persistContacts(updated: List<ContactEntry>) {
        val array = JSONArray()
        updated.forEach { contact ->
            array.put(JSONObject().put("id", contact.id).put("name", contact.name).put("photoUri", contact.photoUri ?: ""))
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
            ChirpUserBarMenu(
                nationalityFlag = nationality?.takeIf { showNationality }?.flag,
                homeCountryFlag = homeCountry?.takeIf { showHomeCountry }?.flag,
                onDestination = { destination ->
                    if (destination == "Profile") showProfile = true
                    else activeUserBarDestination = destination
                }
            )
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
        Box(
            modifier = Modifier.fillMaxWidth().height(270.dp),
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
                val focusedImage = remember(focused?.photoUri) {
                    focused?.photoUri?.let { raw ->
                        runCatching {
                            val uri = Uri.parse(raw)
                            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                            val sample = maxOf(1, maxOf(bounds.outWidth, bounds.outHeight) / 768)
                            val options = BitmapFactory.Options().apply { inSampleSize = sample }
                            context.contentResolver.openInputStream(uri)?.use { stream ->
                                BitmapFactory.decodeStream(stream, null, options)?.asImageBitmap()
                            }
                        }.getOrNull()
                    }
                }
                ChirpOrb(
                    state = selectedState,
                    reduceMotion = reduceMotion,
                    diameter = 236.dp,
                    contactPortrait = focusedImage,
                    focusedContactName = focused?.name,
                    onClick = { promptExpanded = !promptExpanded }
                )
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color(0xFF101A29),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("CONTACTS · ORB FOCUS", color = Color(0xFF65DDF2), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                if (contacts.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        contacts.forEach { contact ->
                            val thumbnail = remember(contact.photoUri) {
                                contact.photoUri?.let { raw ->
                                    runCatching {
                                        val uri = Uri.parse(raw)
                                        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                                        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                                        val sample = maxOf(1, maxOf(bounds.outWidth, bounds.outHeight) / 160)
                                        val options = BitmapFactory.Options().apply { inSampleSize = sample }
                                        context.contentResolver.openInputStream(uri)?.use { stream ->
                                            BitmapFactory.decodeStream(stream, null, options)?.asImageBitmap()
                                        }
                                    }.getOrNull()
                                }
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable {
                                    selectedContactId = contact.id
                                    profilePrefs.edit().putString("selected_contact_id", contact.id).apply()
                                }
                            ) {
                                if (thumbnail != null) {
                                    Image(
                                        bitmap = thumbnail,
                                        contentDescription = "${contact.name} profile photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(58.dp)
                                            .clip(CircleShape)
                                            .border(
                                                width = if (selectedContactId == contact.id) 2.5.dp else 1.dp,
                                                color = if (selectedContactId == contact.id) Color(0xFF45D8F2) else Color(0xFF40516A),
                                                shape = CircleShape
                                            )
                                    )
                                } else {
                                    Surface(
                                        modifier = Modifier
                                            .size(58.dp)
                                            .clip(CircleShape)
                                            .border(
                                                width = if (selectedContactId == contact.id) 2.5.dp else 1.dp,
                                                color = if (selectedContactId == contact.id) Color(0xFF45D8F2) else Color(0xFF40516A),
                                                shape = CircleShape
                                            ),
                                        color = Color(0xFF1A2C43),
                                        shape = CircleShape
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(contact.name.take(1).uppercase(), color = Color(0xFFE4F5FA), fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                Spacer(Modifier.height(5.dp))
                                Text(contact.name, color = Color(0xFFCAD7E6), fontSize = 10.sp, maxLines = 1)
                            }
                        }
                    }
                } else {
                    Text("Add people to your CHIRP circle. Choose one to bring their portrait into the Orb.", color = Color(0xFF8294AD), fontSize = 12.sp)
                }
                OutlinedTextField(
                    value = draftContactName,
                    onValueChange = { draftContactName = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Contact display name") },
                    placeholder = { Text("Enter a name") }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(onClick = {
                        contactPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }) { Text(if (draftPhotoUri == null) "Choose photo" else "Photo selected") }
                    Button(
                        enabled = draftContactName.isNotBlank(),
                        onClick = {
                            val newContact = ContactEntry(
                                id = java.util.UUID.randomUUID().toString(),
                                name = draftContactName.trim(),
                                photoUri = draftPhotoUri
                            )
                            val updated = contacts + newContact
                            persistContacts(updated)
                            selectedContactId = newContact.id
                            profilePrefs.edit().putString("selected_contact_id", newContact.id).apply()
                            draftContactName = ""
                            draftPhotoUri = null
                        }
                    ) { Text("Add contact") }
                }
                if (selectedContact != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Orb focus: ${selectedContact.name}", color = Color(0xFFB8EAF4), fontSize = 12.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                TextButton(onClick = {
                                    editingPhotoContactId = selectedContact.id
                                    contactPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                }) { Text("Change photo") }
                                if (selectedContact.photoUri != null) {
                                    TextButton(onClick = {
                                        persistContacts(contacts.map { contact ->
                                            if (contact.id == selectedContact.id) contact.copy(photoUri = null) else contact
                                        })
                                    }) { Text("Clear photo") }
                                }
                            }
                        }
                        TextButton(onClick = {
                            val updated = contacts.filterNot { it.id == selectedContact.id }
                            persistContacts(updated)
                            selectedContactId = updated.firstOrNull()?.id
                            profilePrefs.edit().putString("selected_contact_id", selectedContactId).apply()
                        }) { Text("Remove contact") }
                    }
                }
                Text(
                    "Select a saved contact to transition their portrait into the Orb. Photos stay on this device in this prototype.",
                    color = Color(0xFF8294AD),
                    fontSize = 11.sp
                )
            }
        }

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
