package com.example.jarvis

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.RecognitionListener
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var recognizer: SpeechRecognizer
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.status)

        ActivityCompat.requestPermissions(
            this, arrayOf(Manifest.permission.RECORD_AUDIO), 1
        )

        findViewById<Button>(R.id.enableButton).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        findViewById<Button>(R.id.listenButton).setOnClickListener {
            startListening()
        }

        recognizer = SpeechRecognizer.createSpeechRecognizer(this)
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onResults(results: Bundle?) {
                val text = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull() ?: return
                statusText.text = text
                handleCommand(text.lowercase())
            }
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onError(error: Int) { statusText.text = "त्रुटि: $error" }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
    }

    private fun startListening() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale("hi", "IN"))
        }
        recognizer.startListening(intent)
    }

    private fun handleCommand(cmd: String) {
        val service = JarvisService.instance
        if (service == null) {
            statusText.text = "पहले एक्सेसिबिलिटी सर्विस चालू करें"
            return
        }
        when {
            "होम" in cmd || "home" in cmd -> service.goHome()
            "वापस" in cmd || "back" in cmd -> service.goBack()
            "नोटिफिकेशन" in cmd -> service.openNotifications()
            "सेटिंग" in cmd && "क्विक" in cmd -> service.openQuickSettings()
            "ऊपर स्वाइप" in cmd -> service.swipeUp()
            "खोलो" in cmd || "open" in cmd -> {
                val name = cmd
                    .replace("खोलो", "")
                    .replace("open", "")
                    .trim()
                service.launchApp(name)
            }
            "क्लिक" in cmd -> {
                val label = cmd.replace("क्लिक", "").trim()
                service.clickByText(label)
            }
        }
    }

    override fun onDestroy() {
        recognizer.destroy()
        super.onDestroy()
    }
}
