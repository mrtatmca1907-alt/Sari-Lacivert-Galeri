package com.atmaca.hashtag

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { HashtagApp() }
    }
}

@Composable
private fun HashtagApp() {
    var hashtag by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("Bir hashtag yazıp aramayı başlat.") }
    MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF6750A4))) {
        Surface(Modifier.fillMaxSize(), color = Color(0xFFF7F5FA)) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(38.dp))
                Text("HASHTAG", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF35245C))
                Text("Instagram içerik arama", color = Color.Gray, fontSize = 14.sp)
                Spacer(Modifier.height(34.dp))
                OutlinedTextField(
                    value = hashtag,
                    onValueChange = { hashtag = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Hashtag") },
                    placeholder = { Text("#tatil") },
                    shape = RoundedCornerShape(14.dp)
                )
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        val clean = hashtag.trim().removePrefix("#")
                        message = if (clean.isBlank()) "Önce bir hashtag gir." else
                            "#$clean için arama bağlantısı henüz yapılandırılmadı. Instagram sonuçlarını getirmek için yetkili API sunucusu gerekiyor."
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) { Text("İÇERİKLERİ ARA", fontWeight = FontWeight.Bold) }
                Spacer(Modifier.height(24.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(Modifier.padding(18.dp)) {
                        Text("Arama sonucu", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Spacer(Modifier.height(10.dp))
                        Text(message, color = Color(0xFF55515D), lineHeight = 21.sp)
                    }
                }
                Spacer(Modifier.height(20.dp))
                Text("Fotoğraf • Video • Reels", fontWeight = FontWeight.SemiBold, color = Color(0xFF51436D))
                Spacer(Modifier.height(8.dp))
                Text(
                    "Yalnızca herkese açık ve erişim izni bulunan içerikler desteklenir.",
                    color = Color.Gray, fontSize = 12.sp
                )
            }
        }
    }
}
