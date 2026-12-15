package com.habibi.voiceassistant

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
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

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {
    private var recognizedText by mutableStateOf("برای شروع، دکمه صحبت را بزنید.")
    private var statusText by mutableStateOf("برای اجرای فرمان، ابتدا صحبت کنید.")
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startSpeechRecognition()
        else statusText = "برای شنیدن فرمان، اجازه میکروفون لازم است."
    }

    private val speechLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
        recognizedText = matches?.firstOrNull() ?: ""
        statusText = if (recognizedText.isBlank()) "گفتار تشخیص داده نشد." else "گفتار دریافت شد. برای اجرای آن دکمه اجرای فرمان را بزنید."
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("دستیار صوتی حبیبی", style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.height(8.dp))
                        Text("فارسی و دری", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(24.dp))
                        Text(recognizedText, style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = {
                                if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                                    startSpeechRecognition()
                                } else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("🎙 صحبت کن") }
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = { runRecognizedCommand() },
                            enabled = recognizedText.isNotBlank() && recognizedText != "برای شروع، دکمه صحبت را بزنید.",
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("اجرای فرمان") }
                        Spacer(Modifier.height(20.dp))
                        Text(statusText, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }

    override fun onInit(status: Int) {
        ttsReady = status == TextToSpeech.SUCCESS
        if (ttsReady) {
            val result = tts?.setLanguage(Locale("fa", "AF"))
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.setLanguage(Locale("fa", "IR"))
            }
        }
    }

    private fun say(message: String) {
        statusText = message
        if (ttsReady) tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "habibi_reply")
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
            say("سرویس تشخیص گفتار در این گوشی در دسترس نیست.")
        }
    }

    private fun runRecognizedCommand() {
        val command = recognizedText.trim().lowercase(Locale.ROOT)
        when {
            command.contains("وای فای") || command.contains("وای‌فای") || command.contains("wifi") ->
                openSettings(Intent(android.provider.Settings.Panel.ACTION_WIFI), "تنظیمات وای فای باز شد.")
            command.contains("مصرف اینترنت") || command.contains("استفاده اینترنت") ->
                openSettings(Intent(android.provider.Settings.ACTION_DATA_USAGE_SETTINGS), "صفحه مصرف اینترنت باز شد.")
            command.contains("دوربین") || command.contains("کمره") ->
                openSettings(Intent("android.media.action.IMAGE_CAPTURE"), "دوربین باز می‌شود.")
            command.contains("تماس") || command.contains("زنگ بزن") || command.contains("شماره گیری") -> {
                val number = Regex("[+0-9۰-۹]{5,}").find(command)?.value
                if (number != null) {
                    val western = number.map { if (it in '۰'..'۹') '0' + (it - '۰') else it }.joinToString("")
                    openSettings(Intent(Intent.ACTION_DIAL).apply { data = android.net.Uri.parse("tel:$western") }, "صفحه تماس باز شد؛ تماس را خودتان تأیید کنید.")
                } else say("لطفاً فرمان تماس را همراه شماره تلفن بگویید. تماس مستقیم بدون تأیید شما انجام نمی‌شود.")
            }
            command.contains("ایمو") || command.contains("imo") ->
                launchApp("com.imo.android", "برنامه ایمو در گوشی پیدا نشد.")
            command.contains("واتساپ") || command.contains("واتس اپ") ->
                launchApp("com.whatsapp", "برنامه واتساپ در گوشی پیدا نشد.")
            command.contains("تلگرام") ->
                launchApp("org.telegram.messenger", "برنامه تلگرام در گوشی پیدا نشد.")
            command.contains("زنگ") || command.contains("آلارم") || command.contains("alarm") ->
                setAlarmFromCommand(command)
            command.contains("یادآوری") || command.contains("یادم") || command.contains("reminder") ->
                openReminderEditor(command)
            command.contains("تنظیمات") ->
                openSettings(Intent(android.provider.Settings.ACTION_SETTINGS), "تنظیمات گوشی باز شد.")
            else -> say("این فرمان هنوز در نسخه آزمایشی پشتیبانی نمی‌شود.")
        }
    }

    private fun normalizeDigits(value: String): String {
        val persian = "۰۱۲۳۴۵۶۷۸۹"
        val arabic = "٠١٢٣٤٥٦٧٨٩"
        return value.map { ch ->
            when {
                ch in persian -> '0' + persian.indexOf(ch)
                ch in arabic -> '0' + arabic.indexOf(ch)
                else -> ch
            }
        }.joinToString("")
    }

    private fun setAlarmFromCommand(command: String) {
        val normalized = normalizeDigits(command)
        val match = Regex("(?:ساعت\\s*)?([0-2]?\\d)(?:[:٫.]([0-5]\\d))?").find(normalized)
        val hour = match?.groupValues?.getOrNull(1)?.toIntOrNull()
        val minute = match?.groupValues?.getOrNull(2)?.toIntOrNull() ?: 0
        if (hour == null || hour !in 0..23) {
            say("لطفاً ساعت را با عدد بگویید؛ مثلاً زنگ ساعت ۷ یا ۱۹:۳۰.")
            return
        }
        val alarm = Intent(android.provider.AlarmClock.ACTION_SET_ALARM).apply {
            putExtra(android.provider.AlarmClock.EXTRA_HOUR, hour)
            putExtra(android.provider.AlarmClock.EXTRA_MINUTES, minute)
            putExtra(android.provider.AlarmClock.EXTRA_MESSAGE, "زنگ دستیار صوتی حبیبی")
            putExtra(android.provider.AlarmClock.EXTRA_SKIP_UI, false)
        }
        openSettings(alarm, "صفحه تنظیم زنگ باز شد؛ ذخیره زنگ را تأیید کنید.")
    }

    private fun openReminderEditor(command: String) {
        val title = command.replace("یادآوری کن", "")
            .replace("یادم بنداز", "")
            .replace("برایم یادآوری کن", "")
            .trim().ifBlank { "یادآوری جدید" }
        val event = Intent(Intent.ACTION_INSERT).apply {
            data = android.provider.CalendarContract.Events.CONTENT_URI
            putExtra(android.provider.CalendarContract.Events.TITLE, title)
        }
        openSettings(event, "صفحه ثبت یادآوری در تقویم باز شد؛ زمان و ذخیره را خودتان تأیید کنید.")
    }

    private fun openSettings(intent: Intent, success: String) {
        try {
            startActivity(intent)
            say(success)
        } catch (_: Exception) {
            say("باز کردن این بخش در گوشی ممکن نشد.")
        }
    }

    private fun launchApp(packageName: String, missingMessage: String) {
        val launch = packageManager.getLaunchIntentForPackage(packageName)
        if (launch == null) say(missingMessage)
        else {
            startActivity(launch)
            say("برنامه باز شد.")
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        super.onDestroy()
    }
}
