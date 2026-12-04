package com.ducexworm.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

val DarkBg = Color(0xFF080808)
val SurfaceBg = Color(0xFF141416)
val Crimson = Color(0xFFD71920)
val TextPrimary = Color(0xFFF0F0F0)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { ChatScreen() } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen() {
    var inputText by remember { mutableStateOf("") }
    var currentResponse by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    
    // GANTI IP INI DENGAN IP PC/TERMUX ANDA JIKA MENGGUNAKAN EMULATOR/HP LAIN
    // Jika backend jalan di HP yang sama via Termux, gunakan 127.0.0.1 (TAPI Android butuh cleartext traffic)
    val backendUrl = "http://10.0.2.2:8000/v1/chat" 

    Column(modifier = Modifier.fillMaxSize().background(DarkBg)) {
        TopAppBar(
            title = { Text("Dexcloud 6.5", color = TextPrimary, fontWeight = FontWeight.Bold) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceBg)
        )

        // Area Chat (Menampilkan hasil streaming)
        Box(modifier = Modifier.weight(1f).padding(16.dp).fillMaxWidth()) {
            if (currentResponse.isNotEmpty()) {
                Text(
                    text = currentResponse,
                    color = TextPrimary,
                    modifier = Modifier.background(SurfaceBg, RoundedCornerShape(8.dp)).padding(12.dp).fillMaxWidth()
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().background(SurfaceBg).padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Ketik pesan...", color = Color.Gray) },
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedBorderColor = Crimson,
                    unfocusedBorderColor = Color.Gray,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    if (inputText.isNotBlank() && !isLoading) {
                        isLoading = true
                        currentResponse = ""
                        val prompt = inputText
                        inputText = ""
                        
                        scope.launch(Dispatchers.IO) {
                            try {
                                val client = OkHttpClient()
                                val json = JSONObject().apply { put("prompt", prompt) }
                                val body = json.toString().toRequestBody("application/json".toMediaType())
                                val request = Request.Builder().url(backendUrl).post(body).build()

                                client.newCall(request).execute().use { response ->
                                    if (!response.isSuccessful) throw Exception("HTTP ${response.code}")
                                    val source = response.body?.source() ?: throw Exception("No body")
                                    
                                    while (!source.exhausted()) {
                                        val line = source.readUtf8Line() ?: break
                                        if (line.startsWith("data: ")) {
                                            val dataStr = line.substring(6)
                                            try {
                                                val jsonObj = JSONObject(dataStr)
                                                if (jsonObj.has("text")) {
                                                    val textChunk = jsonObj.getString("text")
                                                    withContext(Dispatchers.Main) {
                                                        currentResponse += textChunk
                                                    }
                                                }
                                            } catch (e: Exception) { /* Ignore parse errors for empty lines */ }
                                        }
                                    }
                                }
                            } catch (e: Exception) {
                                withContext(Dispatchers.Main) { currentResponse = "Error: ${e.message}" }
                            } finally {
                                withContext(Dispatchers.Main) { isLoading = false }
                            }
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Crimson),
                enabled = !isLoading
            ) {
                Text(if (isLoading) "..." else "Kirim", color = Color.White)
            }
        }
    }
}
