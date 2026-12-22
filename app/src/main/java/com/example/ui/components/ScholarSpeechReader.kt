package com.example.ui.components

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

@Stable
class ScholarSpeechReader(private val context: Context) {
    private var tts: TextToSpeech? = null
    private var isReady by mutableStateOf(false)
    var activeItemId by mutableStateOf<String?>(null)
        private set

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    isReady = true
                    tts?.setSpeechRate(0.95f)
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            activeItemId = utteranceId
                        }

                        override fun onDone(utteranceId: String?) {
                            if (activeItemId == utteranceId) {
                                activeItemId = null
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            if (activeItemId == utteranceId) {
                                activeItemId = null
                            }
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            if (activeItemId == utteranceId) {
                                activeItemId = null
                            }
                        }
                    })
                }
            }
        }
    }

    fun toggleSpeak(
        itemId: String,
        titleBn: String,
        banglaText: String
    ) {
        val engine = tts
        if (engine == null || !isReady) {
            Toast.makeText(
                context,
                "ডিভাইসের অডিও পাঠ (TTS) ইঞ্জিন প্রস্তুত হচ্ছে…",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (activeItemId == itemId) {
            stop()
            return
        }

        runCatching {
            engine.stop()
            val bnLocale = Locale.forLanguageTag("bn-BD")
            val langResult = engine.setLanguage(bnLocale)
            if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                engine.setLanguage(Locale.forLanguageTag("bn-IN"))
            }

            val fullScript = buildString {
                if (titleBn.isNotBlank()) {
                    append(titleBn)
                    append("। ")
                }
                append(banglaText)
            }.take(3800)

            activeItemId = itemId
            val params = Bundle()
            engine.speak(fullScript, TextToSpeech.QUEUE_FLUSH, params, itemId)
        }.onFailure {
            activeItemId = null
            Toast.makeText(
                context,
                "এই ডিভাইসে বাংলা অডিও পাঠ উপলব্ধ নেই",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun stop() {
        runCatching {
            tts?.stop()
        }
        activeItemId = null
    }

    fun shutdown() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        activeItemId = null
    }
}

@Composable
fun rememberScholarSpeechReader(): ScholarSpeechReader {
    val context = LocalContext.current
    val reader = remember(context) { ScholarSpeechReader(context) }
    DisposableEffect(reader) {
        onDispose {
            reader.shutdown()
        }
    }
    return reader
}
