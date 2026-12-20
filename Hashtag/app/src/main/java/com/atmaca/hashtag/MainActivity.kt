package com.atmaca.hashtag

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

private data class MediaItem(val type: String, val caption: String, val permalink: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { HashtagApp { link -> runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link))) } } }
    }
}

@Composable
private fun HashtagApp(openLink: (String) -> Unit) {
    var hashtag by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("Bir hashtag yazıp aramayı başlat.") }
    var results by remember { mutableStateOf(emptyList<MediaItem>()) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF6750A4))) {
        Surface(Modifier.fillMaxSize(), color = Color(0xFFF7F5FA)) {
            Column(Modifier.fillMaxSize().padding(20.dp)) {
                Text("HASHTAG", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF35245C))
                Text("Instagram içerik arama", color = Color.Gray, fontSize = 14.sp)
                Spacer(Modifier.height(24.dp))
                OutlinedTextField(value = hashtag, onValueChange = { hashtag = it }, modifier = Modifier.fillMaxWidth(),
                    singleLine = true, label = { Text("Hashtag") }, placeholder = { Text("#tatil") },
                    shape = RoundedCornerShape(14.dp))
                Spacer(Modifier.height(12.dp))
                Button(enabled = !loading, onClick = {
                    val clean = hashtag.trim().removePrefix("#").trim()
                    if (!clean.matches(Regex("[A-Za-z0-9_.]{1,100}"))) {
                        message = "Geçerli bir hashtag gir."
                        results = emptyList()
                    } else if (BuildConfig.HASHTAG_API_BASE_URL.isBlank()) {
                        message = "Arama servisi henüz bağlanmadı. Gerçek Instagram sonuçları için yetkili API sunucusu yapılandırılmalı."
                        results = emptyList()
                    } else {
                        loading = true
                        message = "#$clean aranıyor…"
                        scope.launch {
                            try {
                                results = withContext(Dispatchers.IO) { searchHashtag(clean) }
                                message = if (results.isEmpty()) "#$clean için sonuç bulunamadı." else "${results.size} içerik bulundu."
                            } catch (e: Exception) {
                                message = "Arama başarısız: ${e.message ?: "Sunucuya ulaşılamadı"}"
                            } finally { loading = false }
                        }
                    }
                }, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp)) {
                    if (loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
                    else Text("İÇERİKLERİ ARA", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(16.dp))
                Text(message, color = Color(0xFF55515D), lineHeight = 21.sp)
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f, fill = false)) {
                    items(results) { item ->
                        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                            Column(Modifier.padding(14.dp)) {
                                Text(item.type, fontWeight = FontWeight.Bold, color = Color(0xFF51436D))
                                if (item.caption.isNotBlank()) Text(item.caption, maxLines = 3)
                                Text("Instagram'da aç", color = Color(0xFF6750A4),
                                    modifier = Modifier.clickable { openLink(item.permalink) }.padding(top = 8.dp))
                            }
                        }
                    }
                }
                Text("Fotoğraf • Video • Reels", fontWeight = FontWeight.SemiBold, color = Color(0xFF51436D))
                Text("Yalnızca herkese açık ve erişim izni bulunan içerikler.", color = Color.Gray, fontSize = 12.sp)
            }
        }
    }
}

private fun searchHashtag(tag: String): List<MediaItem> {
    val base = BuildConfig.HASHTAG_API_BASE_URL.trimEnd('/')
    val encoded = URLEncoder.encode(tag, "UTF-8")
    val connection = (URL("$base/v1/hashtag?tag=$encoded").openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 15000
        readTimeout = 20000
        setRequestProperty("Accept", "application/json")
    }
    try {
        val code = connection.responseCode
        val stream = if (code in 200..299) connection.inputStream else connection.errorStream
        val body = stream.bufferedReader().use { it.readText() }
        if (code !in 200..299) throw IllegalStateException("HTTP $code")
        val array = JSONObject(body).optJSONArray("items") ?: return emptyList()
        return (0 until array.length()).mapNotNull { index ->
            val obj = array.optJSONObject(index) ?: return@mapNotNull null
            val permalink = obj.optString("permalink")
            if (permalink.isBlank()) return@mapNotNull null
            MediaItem(obj.optString("media_type", "İçerik"), obj.optString("caption"), permalink)
        }
    } finally { connection.disconnect() }
}
