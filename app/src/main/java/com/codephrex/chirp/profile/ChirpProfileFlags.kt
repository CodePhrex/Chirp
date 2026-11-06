package com.codephrex.chirp.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale

data class ChirpCountry(val code: String, val name: String, val flag: String)

fun flagForCountry(code: String): String {
    if (code.length != 2) return "🏳️"
    return code.uppercase(Locale.ROOT).map { char ->
        String(Character.toChars(0x1F1E6 + (char - 'A')))
    }.joinToString("")
}

val chirpCountries: List<ChirpCountry> by lazy {
    Locale.getISOCountries().mapNotNull { code ->
        val name = Locale("", code).getDisplayCountry(Locale.ENGLISH)
        if (name.isBlank()) null else ChirpCountry(code, name, flagForCountry(code))
    }.sortedBy { it.name.lowercase(Locale.ROOT) }
}

@Composable
fun CountryPickerDialog(
    title: String,
    selectedCode: String?,
    onDismiss: () -> Unit,
    onSelect: (ChirpCountry?) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        chirpCountries.filter {
            it.name.contains(query.trim(), ignoreCase = true) ||
                it.code.contains(query.trim(), ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, color = Color(0xFFF5F7FA)) },
        text = {
            Column {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Search countries") },
                    placeholder = { Text("Country name or code") }
                )
                Spacer(Modifier.height(10.dp))
                LazyColumn(modifier = Modifier.height(360.dp)) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { onSelect(null) }.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("✕", modifier = Modifier.padding(end = 12.dp))
                            Text("Not set", color = Color(0xFFD4DCE7))
                        }
                    }
                    items(filtered, key = { it.code }) { country ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(country) }
                                .semantics { contentDescription = "${country.name}, country flag" }
                                .padding(horizontal = 10.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(country.flag, modifier = Modifier.padding(end = 12.dp))
                            Text(country.name, modifier = Modifier.weight(1f), color = Color(0xFFE6EDF7))
                            if (country.code == selectedCode) {
                                Text("Selected", color = Color(0xFF65DDF2), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
        containerColor = Color(0xFF111B2B)
    )
}

@Composable
fun ChirpProfileFlagsScreen(
    nationality: ChirpCountry?,
    homeCountry: ChirpCountry?,
    showNationality: Boolean,
    showHomeCountry: Boolean,
    onNationalityChange: (ChirpCountry?) -> Unit,
    onHomeCountryChange: (ChirpCountry?) -> Unit,
    onShowNationalityChange: (Boolean) -> Unit,
    onShowHomeCountryChange: (Boolean) -> Unit,
    displayName: String,
    onDisplayNameChange: (String) -> Unit,
    bio: String,
    onBioChange: (String) -> Unit,
    activityStatus: String,
    onActivityStatusChange: (String) -> Unit,
    mindDraft: String,
    onMindDraftChange: (String) -> Unit,
    mindUpdate: String,
    onPublishMind: () -> Unit,
    onBack: () -> Unit
) {
    var pickingNationality by remember { mutableStateOf(false) }
    var pickingHome by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth().padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TextButton(onClick = onBack) { Text("‹  Back to CHIRP") }
        Text("Your CHIRP profile", color = Color(0xFFF5F7FA), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        ChirpProfileIdentitySection(
            displayName = displayName,
            onDisplayNameChange = onDisplayNameChange,
            bio = bio,
            onBioChange = onBioChange,
            activityStatus = activityStatus,
            onActivityStatusChange = onActivityStatusChange,
            mindDraft = mindDraft,
            onMindDraftChange = onMindDraftChange,
            mindUpdate = mindUpdate,
            onPublishMind = onPublishMind
        )
        Text(
            "Choose the flags you want others to see. These are optional and self-declared.",
            color = Color(0xFF94A3B8),
            style = MaterialTheme.typography.bodyMedium
        )

        CountryChoiceCard(
            title = "Nationality",
            description = "The nationality or national identity you choose to represent.",
            country = nationality,
            visible = showNationality,
            onChoose = { pickingNationality = true },
            onVisibilityChange = onShowNationalityChange,
            onClear = { onNationalityChange(null) }
        )
        CountryChoiceCard(
            title = "Home country",
            description = "The country you consider home.",
            country = homeCountry,
            visible = showHomeCountry,
            onChoose = { pickingHome = true },
            onVisibilityChange = onShowHomeCountryChange,
            onClear = { onHomeCountryChange(null) }
        )
        Text(
            "Your selections are not verified citizenship or residence information. CHIRP does not infer them from your location.",
            color = Color(0xFF71839C),
            style = MaterialTheme.typography.bodySmall
        )
    }

    if (pickingNationality) {
        CountryPickerDialog("Choose nationality", nationality?.code, { pickingNationality = false }) {
            onNationalityChange(it)
            pickingNationality = false
        }
    }
    if (pickingHome) {
        CountryPickerDialog("Choose home country", homeCountry?.code, { pickingHome = false }) {
            onHomeCountryChange(it)
            pickingHome = false
        }
    }
}

@Composable
private fun CountryChoiceCard(
    title: String,
    description: String,
    country: ChirpCountry?,
    visible: Boolean,
    onChoose: () -> Unit,
    onVisibilityChange: (Boolean) -> Unit,
    onClear: () -> Unit
) {
    Surface(color = Color(0xFF111B2B), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, color = Color(0xFFF5F7FA), fontWeight = FontWeight.SemiBold)
            Text(description, color = Color(0xFF94A3B8), style = MaterialTheme.typography.bodySmall)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(country?.flag ?: "🏳️", modifier = Modifier.padding(end = 10.dp))
                Text(country?.name ?: "Not selected", modifier = Modifier.weight(1f), color = Color(0xFFE6EDF7))
                TextButton(onClick = onChoose) { Text(if (country == null) "Choose" else "Change") }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Show in profile and user bar", color = Color(0xFFD4DCE7))
                    Text("Visible only when a country is selected", color = Color(0xFF71839C), style = MaterialTheme.typography.labelSmall)
                }
                Switch(checked = visible, onCheckedChange = onVisibilityChange, enabled = country != null)
            }
            if (country != null) {
                TextButton(onClick = onClear) { Text("Clear selection") }
            }
        }
    }
}

@Composable
private fun ChirpProfileIdentitySection(
    displayName: String,
    onDisplayNameChange: (String) -> Unit,
    bio: String,
    onBioChange: (String) -> Unit,
    activityStatus: String,
    onActivityStatusChange: (String) -> Unit,
    mindDraft: String,
    onMindDraftChange: (String) -> Unit,
    mindUpdate: String,
    onPublishMind: () -> Unit
) {
    var statusMenuExpanded by remember { mutableStateOf(false) }
    val statuses = listOf("Available", "Listening", "Transmitting", "Busy", "Offline")
    Surface(color = Color(0xFF111B2B), shape = RoundedCornerShape(18.dp)) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("PROFILE DETAILS", color = Color(0xFF65DDF2), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
            OutlinedTextField(
                value = displayName,
                onValueChange = onDisplayNameChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Display name") },
                placeholder = { Text("How people see you") }
            )
            OutlinedTextField(
                value = bio,
                onValueChange = onBioChange,
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 4,
                label = { Text("Bio") },
                placeholder = { Text("A little about you…") }
            )
            Text("ACTIVITY STATUS", color = Color(0xFF65DDF2), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(color = Color(0xFF163A3A), shape = RoundedCornerShape(50)) {
                    Text("●  $activityStatus", color = Color(0xFF8CE6C1), modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), style = MaterialTheme.typography.labelMedium)
                }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { statusMenuExpanded = true }) { Text("Change") }
                DropdownMenu(expanded = statusMenuExpanded, onDismissRequest = { statusMenuExpanded = false }) {
                    statuses.forEach { status ->
                        DropdownMenuItem(
                            text = { Text(status) },
                            onClick = {
                                onActivityStatusChange(status)
                                statusMenuExpanded = false
                            }
                        )
                    }
                }
            }
            Text("WHAT'S ON YOUR MIND?", color = Color(0xFF65DDF2), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
            OutlinedTextField(
                value = mindDraft,
                onValueChange = onMindDraftChange,
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 4,
                label = { Text("Share an update") },
                placeholder = { Text("What's happening with you?") }
            )
            Button(
                onClick = onPublishMind,
                enabled = mindDraft.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Share with my circle") }
            if (mindUpdate.isNotBlank()) {
                Surface(color = Color(0xFF0B2634), shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("YOUR LATEST UPDATE", color = Color(0xFF65DDF2), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        Text(mindUpdate, color = Color(0xFFE6EDF7), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            Text(
                "Your profile details and update are saved on this device for now. Sharing with other CHIRP users will activate when account sync is connected.",
                color = Color(0xFF71839C),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

