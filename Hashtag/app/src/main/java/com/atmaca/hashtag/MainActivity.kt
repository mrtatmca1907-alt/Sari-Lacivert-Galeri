package com.atmaca.hashtag

import android.app.DownloadManager
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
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

private data class MediaItem(val type: String, val caption: String, val permalink: String, val mediaUrl: String)
private class SearchException(message: String) : Exception(message)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { HashtagApp(onOpenLink = { link ->
            val uri = Uri.parse(link)
            if (uri.scheme == "https" && (uri.host == "instagram.com" || uri.host == "www.instagram.com")) {
                runCatching { startActivity(Intent(Intent.ACTION_VIEW, uri)) }
            }
        }, onDownload = { media -> downloadMedia(media) }) }
    }
}

@Composable
private fun HashtagApp(onOpenLink: (String) -> Unit, onDownload: (MediaItem) -> Unit) {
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
                    } else if (!BuildConfig.HASHTAG_API_BASE_URL.startsWith("https://")) {
                        message = "Güvenli arama servisi henüz yapılandırılmadı."
                        results = emptyList()
                    } else {
                        loading = true
                        message = "#$clean aranıyor…"
                        scope.launch {
                            try {
                                results = withContext(Dispatchers.IO) { searchHashtag(clean) }
                                message = if (results.isEmpty()) "#$clean için sonuç bulunamadı." else "${results.size} içerik bulundu."
                            } catch (e: SearchException) {
                                message = e.message ?: "Arama tamamlanamadı."
                            } catch (_: Exception) {
                                message = "Sunucuya güvenli bağlantı kurulamadı. Daha sonra tekrar dene."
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
                                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                                    Text("Instagram'da aç", color = Color(0xFF6750A4),
                                        modifier = Modifier.clickable { onOpenLink(item.permalink) }.padding(top = 8.dp))
                                    if (item.mediaUrl.isNotBlank()) {
                                        Text("İndir", color = Color(0xFF6750A4), fontWeight = FontWeight.Bold,
                                            modifier = Modifier.clickable { onDownload(item) }.padding(top = 8.dp))
                                    }
                                }
                            }
                        }
                    }
                }
                Text("Fotoğraf • Video • Reels", fontWeight = FontWeight.SemiBold, color = Color(0xFF51436D))
                Text("Yalnızca herkese açık ve API üzerinden erişim izni bulunan içerikler.", color = Color.Gray, fontSize = 12.sp)
            }
        }
    }
}

private fun searchHashtag(tag: String): List<MediaItem> {
    val base = BuildConfig.HASHTAG_API_BASE_URL.trimEnd('/')
    val baseUri = Uri.parse(base)
    if (baseUri.scheme != "https" || baseUri.host.isNullOrBlank()) throw SearchException("Güvenli API adresi geçersiz.")
    val encoded = URLEncoder.encode(tag, "UTF-8")
    val connection = (URL("$base/v1/hashtag?tag=$encoded").openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 12000
        readTimeout = 15000
        instanceFollowRedirects = false
        setRequestProperty("Accept", "application/json")
        setRequestProperty("User-Agent", "Hashtag-Android/1.2")
    }
    try {
        val code = connection.responseCode
        if (code == 429) throw SearchException("Arama sınırına ulaşıldı. Bekleyip daha sonra tekrar dene.")
        if (code == 401 || code == 403) throw SearchException("API erişimi yetkili değil. Sunucu ayarları kontrol edilmeli.")
        if (code !in 200..299) throw SearchException("Arama servisi geçici olarak yanıt vermiyor (HTTP $code).")
        val body = connection.inputStream.use { input ->
            val output = java.io.ByteArrayOutputStream()
            val buffer = ByteArray(8192)
            var total = 0
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                total += count
                if (total > 2 * 1024 * 1024) throw SearchException("Sunucu yanıtı beklenenden büyük.")
                output.write(buffer, 0, count)
            }
            output.toString("UTF-8")
        }
        val array = JSONObject(body).optJSONArray("items") ?: return emptyList()
        return (0 until minOf(array.length(), 100)).mapNotNull { index ->
            val obj = array.optJSONObject(index) ?: return@mapNotNull null
            val permalink = obj.optString("permalink")
            val uri = Uri.parse(permalink)
            if (uri.scheme != "https" || (uri.host != "instagram.com" && uri.host != "www.instagram.com")) return@mapNotNull null
            MediaItem(obj.optString("media_type", "İçerik").take(20), obj.optString("caption").take(500), permalink, obj.optString("media_url"))
        }
    } finally { connection.disconnect() }
}

private fun MainActivity.downloadMedia(item: MediaItem) {
    val uri = Uri.parse(item.mediaUrl)
    val host = uri.host?.lowercase().orEmpty()
    val allowedHost = host == "fbcdn.net" || host.endsWith(".fbcdn.net") ||
        host == "cdninstagram.com" || host.endsWith(".cdninstagram.com")
    if (uri.scheme != "https" || !allowedHost) return
    val extension = if (item.type.equals("VIDEO", true)) "mp4" else "jpg"
    val request = DownloadManager.Request(uri)
        .setTitle("Hashtag içerik indiriliyor")
        .setDescription("İçerik İndirilenler klasörüne kaydediliyor")
        .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
        .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS,
            "Hashtag_${System.currentTimeMillis()}.$extension")
    val manager = getSystemService(DownloadManager::class.java) ?: return
    manager.enqueue(request)
}
