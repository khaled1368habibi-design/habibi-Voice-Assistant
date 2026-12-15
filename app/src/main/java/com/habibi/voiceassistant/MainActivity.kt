package com.habibi.voiceassistant

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.util.Locale

class MainActivity : ComponentActivity() {
    private var recognizedText by mutableStateOf("برای شروع، دکمه صحبت را بزنید.")
    private var statusText by mutableStateOf("نسخه آزمایشی — شناسایی صاحب صدا هنوز اضافه نشده است.")

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startSpeechRecognition()
        else statusText = "برای شنیدن فرمان، اجازه میکروفون لازم است."
    }

    private val speechLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val matches = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
        recognizedText = matches?.firstOrNull() ?: "گفتار تشخیص داده نشد."
        statusText = "متن گفتار دریافت شد؛ هنوز هیچ فرمانی اجرا نمی‌شود."
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("دستیار صوتی حبیبی", style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.height(12.dp))
                        Text("فارسی و دری", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(28.dp))
                        Text(recognizedText, style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = {
                                if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) ==
                                    PackageManager.PERMISSION_GRANTED
                                ) startSpeechRecognition()
                                else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("صحبت کن") }
                        Spacer(Modifier.height(20.dp))
                        Text(statusText, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }

    private fun startSpeechRecognition() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fa-AF")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "fa-AF")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "فرمان خود را به فارسی یا دری بگویید")
        }
        try {
            speechLauncher.launch(intent)
        } catch (_: Exception) {
            statusText = "سرویس تشخیص گفتار در این گوشی در دسترس نیست."
        }
    }
}
