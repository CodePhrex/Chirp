package com.codephrex.chirp

import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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

data class ChirpActivityPost(val id: String, val author: String, val message: String, val createdAt: Long)

fun readChirpActivityPosts(raw: String?): List<ChirpActivityPost> = runCatching {
    val array = JSONArray(raw ?: "[]")
    List(array.length()) { index ->
        val item = array.getJSONObject(index)
        ChirpActivityPost(item.getString("id"), item.optString("author", "You"), item.getString("message"), item.optLong("createdAt", 0L))
    }.sortedByDescending { it.createdAt }
}.getOrDefault(emptyList())

fun encodeChirpActivityPosts(posts: List<ChirpActivityPost>): String {
    val array = JSONArray()
    posts.forEach { post ->
        array.put(JSONObject().put("id", post.id).put("author", post.author).put("message", post.message).put("createdAt", post.createdAt))
    }
    return array.toString()
}

@Composable
fun ChirpActivityFeed(posts: List<ChirpActivityPost>, displayName: String, onPublish: (String) -> Unit) {
    var draft by remember { mutableStateOf("") }
    Surface(modifier = Modifier.fillMaxWidth(), color = Color(0xCC0A1A2D), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row {
                Column(Modifier.weight(1f)) {
                    Text("MAIN ACTIVITY FEED", color = Color(0xFF62DFFF), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Text("Your CHIRP circle, at a glance", color = Color(0xFFF5FBFF), fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                }
                Text("LOCAL", color = Color(0xFF91A8C2), fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
            OutlinedTextField(value = draft, onValueChange = { if (it.length <= 500) draft = it }, modifier = Modifier.fillMaxWidth(), minLines = 2, maxLines = 4, label = { Text("What's happening?") }, placeholder = { Text("Share an update with your circle") })
            Row {
                Text("${draft.length}/500", color = Color(0xFF8294AD), fontSize = 10.sp, modifier = Modifier.weight(1f))
                Button(enabled = draft.isNotBlank(), onClick = { onPublish(draft.trim()); draft = "" }) { Text("Post update") }
            }
            if (posts.isEmpty()) {
                Surface(color = Color(0xFF0B263B), shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("Your feed starts here", color = Color(0xFFF5FBFF), fontWeight = FontWeight.SemiBold)
                        Text("Your posts are saved on this device. Contact, channel and party activity will appear here when the CHIRP feed service is connected.", color = Color(0xFF9BAEC4), fontSize = 12.sp)
                    }
                }
            } else {
                posts.take(20).forEach { post ->
                    Surface(color = Color(0xFF0B263B), shape = RoundedCornerShape(14.dp)) {
                        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row {
                                Text(post.author.ifBlank { displayName.ifBlank { "You" } }, color = Color(0xFF62DFFF), fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                Text(SimpleDateFormat("MMM d · h:mm a", Locale.getDefault()).format(Date(post.createdAt)), color = Color(0xFF8294AD), fontSize = 10.sp)
                            }
                            Text(post.message, color = Color(0xFFE7F1FB), fontSize = 14.sp)
                        }
                    }
                }
            }
            Text("Posts are local-only in this build; nothing is sent to other CHIRP users yet.", color = Color(0xFF71839C), fontSize = 10.sp)
        }
    }
}
