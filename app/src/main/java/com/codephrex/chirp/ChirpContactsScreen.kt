package com.codephrex.chirp

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.codephrex.chirp.orb.OrbCategory
import com.codephrex.chirp.orb.OrbStyle

data class ChirpContact(
    val id: String,
    val name: String,
    val photoUri: String?,
    val orbColor: Long = 0xFF45D8F2L,
    val orbSizeDp: Float = 236f,
    val wallpaperUri: String? = null,
    val orbStyleId: String = OrbStyle.LIQUID_DROP.id
)

@Composable
fun ChirpContactsScreen(
    contacts: List<ChirpContact>,
    selectedContactId: String?,
    draftPhotoSelected: Boolean,
    modifier: Modifier = Modifier,
    onAddContact: (String) -> Unit,
    onChooseNewPhoto: () -> Unit,
    onChangePhoto: (String) -> Unit,
    onClearPhoto: (String) -> Unit,
    onSelectForOrb: (String) -> Unit,
    onRemoveContact: (String) -> Unit,
    onOrbColorChange: (String, Long) -> Unit,
    onOrbSizeChange: (String, Float) -> Unit,
    onOrbStyleChange: (String, String) -> Unit,
    onChangeWallpaper: (String) -> Unit,
    onClearWallpaper: (String) -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var newContactName by remember { mutableStateOf("") }
    val filteredContacts = contacts.filter { it.name.contains(searchQuery.trim(), ignoreCase = true) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF080E19))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(color = Color(0xFF142B40), shape = RoundedCornerShape(15.dp)) {
                Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.People, contentDescription = null, tint = Color(0xFF65DDF2), modifier = Modifier.size(27.dp))
                }
            }
            Column {
                Text("Your Contacts", color = Color(0xFFF5F7FA), fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text("${contacts.size} saved ${if (contacts.size == 1) "contact" else "contacts"}", color = Color(0xFF8294AD), fontSize = 12.sp)
            }
        }

        Text(
            "Build your CHIRP circle. Choose a person to focus the Orb, or add a contact photo.",
            color = Color(0xFF9BAEC4),
            fontSize = 13.sp
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = "Search contacts") },
            label = { Text("Search contacts") },
            placeholder = { Text("Find someone in your circle") }
        )

        Surface(color = Color(0xFF101A29), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.Add, contentDescription = null, tint = Color(0xFF65DDF2))
                    Text("Add a contact", color = Color(0xFFF5F7FA), fontWeight = FontWeight.SemiBold)
                }
                OutlinedTextField(
                    value = newContactName,
                    onValueChange = { newContactName = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Display name") },
                    placeholder = { Text("Enter a name") }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onChooseNewPhoto) { Text(if (draftPhotoSelected) "Photo selected" else "Add photo") }
                    Spacer(Modifier.weight(1f))
                    Button(
                        enabled = newContactName.isNotBlank(),
                        onClick = {
                            onAddContact(newContactName.trim())
                            newContactName = ""
                        }
                    ) { Text("Save contact") }
                }
            }
        }

        Text("MY CIRCLE", color = Color(0xFF65DDF2), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)

        if (filteredContacts.isEmpty()) {
            Surface(color = Color(0xFF101A29), shape = RoundedCornerShape(18.dp)) {
                Column(
                    Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Outlined.People, contentDescription = null, tint = Color(0xFF54718F), modifier = Modifier.size(38.dp))
                    Text(if (contacts.isEmpty()) "Your circle starts here" else "No contacts found", color = Color(0xFFF5F7FA), fontWeight = FontWeight.SemiBold)
                    Text(
                        if (contacts.isEmpty()) "Add a contact above to create your first local contact card." else "Try another name.",
                        color = Color(0xFF8294AD),
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            filteredContacts.forEach { contact ->
                val portrait = remember(contact.photoUri) {
                    contact.photoUri?.let { raw ->
                        runCatching {
                            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                            context.contentResolver.openInputStream(Uri.parse(raw))?.use {
                                BitmapFactory.decodeStream(it, null, bounds)
                            }
                            val sample = maxOf(1, maxOf(bounds.outWidth, bounds.outHeight) / 192)
                            val options = BitmapFactory.Options().apply { inSampleSize = sample }
                            context.contentResolver.openInputStream(Uri.parse(raw))?.use {
                                BitmapFactory.decodeStream(it, null, options)?.asImageBitmap()
                            }
                        }.getOrNull()
                    }
                }
                Surface(
                    color = Color(0xFF101A29),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            if (portrait != null) {
                                Image(
                                    bitmap = portrait,
                                    contentDescription = "${contact.name} profile photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(54.dp).clip(CircleShape).border(1.5.dp, Color(0xFF45D8F2), CircleShape)
                                )
                            } else {
                                Surface(color = Color(0xFF1A2C43), shape = CircleShape, modifier = Modifier.size(54.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(contact.name.take(1).uppercase(), color = Color(0xFFE4F5FA), fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                    }
                                }
                            }
                            Column(Modifier.weight(1f)) {
                                Text(contact.name, color = Color(0xFFF5F7FA), fontWeight = FontWeight.SemiBold)
                                Text(if (selectedContactId == contact.id) "Current Orb focus" else "Saved on this device", color = if (selectedContactId == contact.id) Color(0xFF65DDF2) else Color(0xFF8294AD), fontSize = 11.sp)
                            }
                            Icon(Icons.Outlined.Person, contentDescription = "Contact", tint = Color(0xFF54718F))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(onClick = { onSelectForOrb(contact.id) }) {
                                Text(if (selectedContactId == contact.id) "On Home Orb" else "Focus Orb")
                            }
                            TextButton(onClick = { onChangePhoto(contact.id) }) { Text("Photo") }
                            if (contact.photoUri != null) {
                                TextButton(onClick = { onClearPhoto(contact.id) }) { Text("Clear") }
                            }
                        }
                        Text("ORB PERSONALIZATION", color = Color(0xFF62DFFF), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                        Text("Orb category & design", color = Color(0xFFB9C9DA), fontSize = 12.sp)
                        OrbCategory.entries.forEach { category ->
                            Text(category.title.uppercase(), color = Color(0xFF65DDF2), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            Text(category.description, color = Color(0xFF8294AD), fontSize = 10.sp)
                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OrbStyle.inCategory(category).forEach { style ->
                                    Surface(
                                        color = if (contact.orbStyleId == style.id) Color(0xFF17415B) else Color(0xFF172334),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.clickable { onOrbStyleChange(contact.id, style.id) }
                                    ) {
                                        Text(style.title, Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                                            color = if (contact.orbStyleId == style.id) Color(0xFF8BEAFF) else Color(0xFFD4DCE7),
                                            fontSize = 11.sp,
                                            fontWeight = if (contact.orbStyleId == style.id) FontWeight.Bold else FontWeight.Normal)
                                    }
                                }
                            }
                        }
                        Text("Orb color", color = Color(0xFFB9C9DA), fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf(
                                0xFF45D8F2L to "Cyan",
                                0xFF438BFFL to "Blue",
                                0xFF9B7BFFL to "Violet",
                                0xFF62D6A7L to "Mint",
                                0xFFFFB86BL to "Amber",
                                0xFFFF7195L to "Rose"
                            ).forEach { (value, label) ->
                                Surface(
                                    modifier = Modifier.size(30.dp).clip(CircleShape).clickable { onOrbColorChange(contact.id, value) },
                                    color = Color(value),
                                    shape = CircleShape,
                                    border = if (contact.orbColor == value) androidx.compose.foundation.BorderStroke(2.dp, Color.White) else null
                                ) {}
                            }
                        }
                        Text("Orb size · ${contact.orbSizeDp.toInt()} dp", color = Color(0xFFB9C9DA), fontSize = 12.sp)
                        Slider(
                            value = contact.orbSizeDp.coerceIn(180f, 280f),
                            onValueChange = { onOrbSizeChange(contact.id, it) },
                            valueRange = 180f..280f,
                            steps = 9
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Orb backdrop", color = Color(0xFFB9C9DA), fontSize = 12.sp, modifier = Modifier.weight(1f))
                            TextButton(onClick = { onChangeWallpaper(contact.id) }) { Text(if (contact.wallpaperUri == null) "Choose image" else "Change") }
                            if (contact.wallpaperUri != null) TextButton(onClick = { onClearWallpaper(contact.id) }) { Text("Clear") }
                        }
                        Text("The selected image appears behind the Orb. Every design keeps CHIRP's shared cobalt/cyan material and communication-state behavior.", color = Color(0xFF71839C), fontSize = 10.sp)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { onRemoveContact(contact.id) }) { Text("Remove contact") }
                        }
                    }
                }
            }
        }

        Text(
            "Contact cards are currently stored locally on this device. Account-based discovery, invitations, live presence and cross-device sync will be connected through the CHIRP service in the next backend phase.",
            color = Color(0xFF71839C),
            fontSize = 11.sp
        )
        Spacer(Modifier.height(12.dp))
    }
}
