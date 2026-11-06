package com.codephrex.chirp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

private val ChirpNavy = Color(0xFF080E19)
private val ChirpPanel = Color(0xFF101D2D)
private val ChirpCyan = Color(0xFF62E7FF)
private val ChirpMuted = Color(0xFF94A3B8)

@Composable
fun ChirpTalkScreen(selectedChannel: String, onOpenChannels: () -> Unit) {
    var transmitting by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(ChirpNavy).padding(20.dp), horizontalAlignment=Alignment.CenterHorizontally) {
        Text("PUSH TO TALK", color=ChirpCyan, fontSize=12.sp, fontWeight=FontWeight.Bold, letterSpacing=2.sp)
        Spacer(Modifier.height(8.dp))
        Text("Your voice, instantly.", color=Color.White, fontSize=24.sp, fontWeight=FontWeight.Bold)
        Spacer(Modifier.height(22.dp))
        Card(colors=CardDefaults.cardColors(containerColor=ChirpPanel), shape=RoundedCornerShape(18.dp), modifier=Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment=Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("ACTIVE CHANNEL", color=ChirpMuted, fontSize=10.sp, fontWeight=FontWeight.Bold, letterSpacing=1.sp)
                    Text(selectedChannel, color=Color.White, fontSize=18.sp, fontWeight=FontWeight.SemiBold)
                }
                TextButton(onClick=onOpenChannels) { Text("CHANGE", color=ChirpCyan) }
            }
        }
        Spacer(Modifier.weight(1f))
        Surface(onClick={ transmitting = !transmitting }, shape=CircleShape, color=if(transmitting) Color(0xFFB43B55) else Color(0xFF123D5C), modifier=Modifier.size(214.dp)) {
            Box(contentAlignment=Alignment.Center) {
                Surface(shape=CircleShape, color=if(transmitting) Color(0xFFDA526B) else Color(0xFF176D91), modifier=Modifier.size(174.dp)) {
                    Box(contentAlignment=Alignment.Center) {
                        Text(if(transmitting) "RELEASE" else "HOLD TO\nCHIRP", color=Color.White, fontSize=21.sp, fontWeight=FontWeight.ExtraBold, textAlign=TextAlign.Center, lineHeight=26.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(22.dp))
        Text(if(transmitting) "Transmit preview active" else "Tap to preview push-to-talk", color=ChirpCyan, fontSize=14.sp, fontWeight=FontWeight.SemiBold)
        Text("Voice transport is not connected yet. This control does not send audio.", color=ChirpMuted, fontSize=11.sp, textAlign=TextAlign.Center, modifier=Modifier.padding(top=8.dp))
        Spacer(Modifier.weight(1f))
    }
}

@Composable
fun ChirpRecentScreen() {
    var filter by remember { mutableStateOf("All") }
    Column(Modifier.fillMaxSize().background(ChirpNavy).padding(20.dp)) {
        Text("RECENT ACTIVITY", color=ChirpCyan, fontSize=12.sp, fontWeight=FontWeight.Bold, letterSpacing=2.sp)
        Text("Your conversations, at a glance.", color=Color.White, fontSize=23.sp, fontWeight=FontWeight.Bold, modifier=Modifier.padding(top=6.dp,bottom=18.dp))
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            listOf("All","Calls","Channels").forEach { item ->
                FilterChip(selected=filter==item, onClick={filter=item}, label={Text(item)}, colors=FilterChipDefaults.filterChipColors(selectedContainerColor=Color(0xFF123D5C), selectedLabelColor=ChirpCyan))
            }
        }
        Spacer(Modifier.height(22.dp))
        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment=Alignment.Center) {
            Column(horizontalAlignment=Alignment.CenterHorizontally) {
                Text("◷", color=ChirpCyan, fontSize=52.sp)
                Text("Nothing here yet", color=Color.White, fontSize=19.sp, fontWeight=FontWeight.Bold, modifier=Modifier.padding(top=12.dp))
                Text("Your completed voice sessions and channel activity will appear here once voice services are enabled.", color=ChirpMuted, textAlign=TextAlign.Center, fontSize=13.sp, modifier=Modifier.padding(top=8.dp))
            }
        }
    }
}

@Composable
fun ChirpChannelsScreen(context: Context, selectedChannel: String, onSelectChannel: (String) -> Unit) {
    val prefs = remember { context.getSharedPreferences("chirp_channels", Context.MODE_PRIVATE) }
    var channels by remember {
        mutableStateOf(runCatching {
            val a=JSONArray(prefs.getString("channels", "[\\"General\\"]"))
            List(a.length()){a.getString(it)}
        }.getOrDefault(listOf("General")))
    }
    var draft by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().background(ChirpNavy).padding(20.dp)) {
        Text("YOUR CHANNELS", color=ChirpCyan, fontSize=12.sp, fontWeight=FontWeight.Bold, letterSpacing=2.sp)
        Text("Find your frequency.", color=Color.White, fontSize=24.sp, fontWeight=FontWeight.Bold, modifier=Modifier.padding(top=6.dp,bottom=16.dp))
        OutlinedTextField(value=search,onValueChange={search=it},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Search channels")},colors=OutlinedTextFieldDefaults.colors(focusedTextColor=Color.White,unfocusedTextColor=Color.White,focusedBorderColor=ChirpCyan,unfocusedBorderColor=ChirpMuted,focusedLabelColor=ChirpCyan,unfocusedLabelColor=ChirpMuted))
        Spacer(Modifier.height(12.dp))
        Card(colors=CardDefaults.cardColors(containerColor=ChirpPanel),shape=RoundedCornerShape(16.dp),modifier=Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
                Text("CREATE A CHANNEL",color=ChirpCyan,fontSize=11.sp,fontWeight=FontWeight.Bold,letterSpacing=1.sp)
                Row(verticalAlignment=Alignment.CenterVertically) {
                    OutlinedTextField(value=draft,onValueChange={draft=it},modifier=Modifier.weight(1f),singleLine=true,label={Text("Channel name")},colors=OutlinedTextFieldDefaults.colors(focusedTextColor=Color.White,unfocusedTextColor=Color.White,focusedBorderColor=ChirpCyan,unfocusedBorderColor=ChirpMuted))
                    Spacer(Modifier.width(8.dp))
                    Button(onClick={
                        val name=draft.trim().take(32)
                        if(name.isNotEmpty() && channels.none{it.equals(name,true)}) {
                            channels=channels+name
                            prefs.edit().putString("channels",JSONArray(channels).toString()).apply()
                            draft=""
                        }
                    },enabled=draft.trim().isNotEmpty()) { Text("Add") }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("SAVED CHANNELS",color=ChirpMuted,fontSize=11.sp,fontWeight=FontWeight.Bold,letterSpacing=1.sp)
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)) {
            items(channels.filter{it.contains(search,true)}) { channel ->
                Card(colors=CardDefaults.cardColors(containerColor=if(channel==selectedChannel) Color(0xFF123D5C) else ChirpPanel),shape=RoundedCornerShape(14.dp),modifier=Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(14.dp),verticalAlignment=Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(channel,color=Color.White,fontSize=16.sp,fontWeight=FontWeight.SemiBold)
                            Text(if(channel==selectedChannel) "Selected channel" else "Saved on this device",color=ChirpMuted,fontSize=11.sp)
                        }
                        TextButton(onClick={onSelectChannel(channel)}) { Text(if(channel==selectedChannel) "ACTIVE" else "SELECT",color=ChirpCyan) }
                    }
                }
            }
        }
        Text("Channel creation and selection are stored locally. Live channel discovery and shared rooms require the CHIRP server.",color=ChirpMuted,fontSize=11.sp,modifier=Modifier.padding(top=10.dp))
    }
}
