package com.footballclip.editor

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface {
                    EditorScreen()
                }
            }
        }
    }
}

/**
 * Layar utama:
 * 1. Pilih video latihan/pertandingan dari galeri
 * 2. Tentukan titik mulai & selesai (dalam detik) untuk dipotong
 * 3. Ekspor hasil potongan ke penyimpanan aplikasi
 *
 * Fitur berikutnya (gabung klip, slow-motion, teks overlay) tinggal
 * dikembangkan di atas TrimEngine karena sudah pakai Media3 Transformer,
 * yang mendukung composisi multi-klip dan efek kecepatan.
 */
@Composable
fun EditorScreen() {
    val context = LocalContext.current

    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var startSec by remember { mutableStateOf("0") }
    var endSec by remember { mutableStateOf("30") }
    var status by remember { mutableStateOf("Belum ada video dipilih") }
    var isProcessing by remember { mutableStateOf(false) }

    val pickVideo = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedUri = uri
        status = if (uri != null) "Video dipilih: $uri" else "Belum ada video dipilih"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Football Clip Editor", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Potong momen latihan atau pertandingan (1-2 menit) jadi klip siap bagikan.",
            style = MaterialTheme.typography.bodyMedium
        )

        Button(onClick = { pickVideo.launch("video/*") }) {
            Text("Pilih Video dari Galeri")
        }

        OutlinedTextField(
            value = startSec,
            onValueChange = { startSec = it },
            label = { Text("Mulai (detik)") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = endSec,
            onValueChange = { endSec = it },
            label = { Text("Selesai (detik)") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                val uri = selectedUri ?: return@Button
                val startMs = ((startSec.toFloatOrNull() ?: 0f) * 1000).toLong()
                val endMs = ((endSec.toFloatOrNull() ?: 0f) * 1000).toLong()

                if (endMs <= startMs) {
                    status = "Waktu selesai harus lebih besar dari waktu mulai"
                    return@Button
                }

                isProcessing = true
                status = "Memotong video..."

                TrimEngine.trim(
                    context = context,
                    inputUri = uri,
                    startMs = startMs,
                    endMs = endMs,
                    onSuccess = { outputPath ->
                        isProcessing = false
                        status = "Selesai! Tersimpan di:\n$outputPath"
                    },
                    onError = { e ->
                        isProcessing = false
                        status = "Gagal memotong video: ${e.message}"
                    }
                )
            },
            enabled = selectedUri != null && !isProcessing
        ) {
            Text(if (isProcessing) "Memproses..." else "Potong & Simpan")
        }

        Text(status, style = MaterialTheme.typography.bodySmall)
    }
}
