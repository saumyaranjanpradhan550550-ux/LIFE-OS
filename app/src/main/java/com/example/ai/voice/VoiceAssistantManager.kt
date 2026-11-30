package com.example.ai.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

/**
 * Operating states for the LIFE OS Voice Assistant.
 */
enum class VoiceState {
    IDLE,
    LISTENING,
    PROCESSING,
    SPEAKING,
    ERROR
}

/**
 * Supported spoken languages for bilingual voice interaction.
 */
enum class VoiceLanguage(val code: String, val label: String, val locale: Locale) {
    ENGLISH("en-US", "English (EN)", Locale.US),
    HINDI("hi-IN", "हिन्दी (Hindi)", Locale.forLanguageTag("hi-IN"))
}

/**
 * Production-grade Voice Assistant Manager for LIFE OS.
 * Manages device speech-to-text (SpeechRecognizer) and text-to-speech (TTS) engines,
 * providing normalized audio waveform levels, language switching (English/Hindi),
 * live transcription, edit buffer, and graceful hardware/permission fallback.
 */
class VoiceAssistantManager(private val context: Context) {

    private val tag = "VoiceAssistantManager"
    private val mainHandler = Handler(Looper.getMainLooper())

    private val _voiceState = MutableStateFlow(VoiceState.IDLE)
    val voiceState: StateFlow<VoiceState> = _voiceState.asStateFlow()

    private val _recognizedText = MutableStateFlow("")
    val recognizedText: StateFlow<String> = _recognizedText.asStateFlow()

    private val _soundLevel = MutableStateFlow(0f)
    val soundLevel: StateFlow<Float> = _soundLevel.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    private val _language = MutableStateFlow(VoiceLanguage.ENGLISH)
    val language: StateFlow<VoiceLanguage> = _language.asStateFlow()

    private var speechRecognizer: SpeechRecognizer? = null
    private var textToSpeech: TextToSpeech? = null
    private var isTtsReady = false

    init {
        initTts()
    }

    /**
     * Initializes Android Text-To-Speech engine with bilingual locale support.
     */
    private fun initTts() {
        textToSpeech = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isTtsReady = true
                applyTtsLanguage(_language.value)
                textToSpeech?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _voiceState.value = VoiceState.SPEAKING
                    }

                    override fun onDone(utteranceId: String?) {
                        _voiceState.value = VoiceState.IDLE
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _voiceState.value = VoiceState.IDLE
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        _voiceState.value = VoiceState.IDLE
                    }
                })
            } else {
                Log.w(tag, "TextToSpeech initialization returned status: $status")
            }
        }
    }

    private fun applyTtsLanguage(lang: VoiceLanguage) {
        if (!isTtsReady || textToSpeech == null) return
        val result = textToSpeech?.setLanguage(lang.locale)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            Log.w(tag, "Language ${lang.code} not supported by TTS, falling back to English")
            textToSpeech?.setLanguage(Locale.US)
        }
    }

    /**
     * Verifies whether speech recognition is available on this Android device/emulator.
     */
    fun isSpeechRecognitionAvailable(): Boolean {
        return SpeechRecognizer.isRecognitionAvailable(context)
    }

    /**
     * Starts listening to operator speech input via SpeechRecognizer.
     */
    fun startListening() {
        mainHandler.post {
            stopSpeaking()

            if (!isSpeechRecognitionAvailable()) {
                _errorMessage.value = "Speech recognition service is not available on this device. You can type using the keyboard."
                _voiceState.value = VoiceState.ERROR
                return@post
            }

            try {
                if (speechRecognizer == null) {
                    speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)
                    speechRecognizer?.setRecognitionListener(createRecognitionListener())
                }

                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, _language.value.code)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, _language.value.code)
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
                }

                _recognizedText.value = ""
                _errorMessage.value = null
                _voiceState.value = VoiceState.LISTENING
                speechRecognizer?.startListening(intent)
            } catch (e: Exception) {
                Log.e(tag, "Failed to start speech recognition: ${e.message}")
                _errorMessage.value = "Could not activate microphone: ${e.localizedMessage}"
                _voiceState.value = VoiceState.ERROR
            }
        }
    }

    /**
     * Stops listening and lets SpeechRecognizer finish processing final transcription.
     */
    fun stopListening() {
        mainHandler.post {
            try {
                speechRecognizer?.stopListening()
                if (_voiceState.value == VoiceState.LISTENING) {
                    _voiceState.value = VoiceState.PROCESSING
                }
            } catch (e: Exception) {
                Log.w(tag, "Error stopping listening: ${e.message}")
            }
        }
    }

    /**
     * Cancels any active listening session immediately.
     */
    fun cancelListening() {
        mainHandler.post {
            try {
                speechRecognizer?.cancel()
            } catch (_: Exception) {}
            _soundLevel.value = 0f
            if (_voiceState.value == VoiceState.LISTENING || _voiceState.value == VoiceState.PROCESSING) {
                _voiceState.value = VoiceState.IDLE
            }
        }
    }

    /**
     * Reads assistant response text aloud using Text-to-Speech if not muted.
     */
    fun speak(text: String) {
        if (_isMuted.value || !isTtsReady || textToSpeech == null) {
            return
        }

        val cleanSpeechText = cleanTextForSpeech(text)
        if (cleanSpeechText.isBlank()) return

        mainHandler.post {
            try {
                cancelListening()
                _voiceState.value = VoiceState.SPEAKING
                val utteranceId = "life_os_${System.currentTimeMillis()}"
                textToSpeech?.speak(cleanSpeechText, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
            } catch (e: Exception) {
                Log.e(tag, "TTS speak failed: ${e.message}")
                _voiceState.value = VoiceState.IDLE
            }
        }
    }

    /**
     * Stops any ongoing Text-to-Speech playback.
     */
    fun stopSpeaking() {
        mainHandler.post {
            try {
                textToSpeech?.stop()
            } catch (_: Exception) {}
            if (_voiceState.value == VoiceState.SPEAKING) {
                _voiceState.value = VoiceState.IDLE
            }
        }
    }

    /**
     * Toggles speech audio output mute status.
     */
    fun toggleMute() {
        val next = !_isMuted.value
        _isMuted.value = next
        if (next) {
            stopSpeaking()
        }
    }

    /**
     * Sets active spoken language (English / Hindi).
     */
    fun setLanguage(lang: VoiceLanguage) {
        _language.value = lang
        applyTtsLanguage(lang)
    }

    /**
     * Updates recognized text buffer allowing operator review/editing before dispatch.
     */
    fun updateRecognizedText(newText: String) {
        _recognizedText.value = newText
    }

    /**
     * Clears current speech buffer.
     */
    fun clearRecognizedText() {
        _recognizedText.value = ""
    }

    /**
     * Sanitizes response markdown and emojis for clean, natural speech pronunciation.
     */
    fun cleanTextForSpeech(rawText: String): String {
        return rawText
            // Remove code & action blocks
            .replace(Regex("```action[\\s\\S]*?```", RegexOption.IGNORE_CASE), "")
            .replace(Regex("```[\\s\\S]*?```"), "")
            .replace(Regex("`[^`]+`"), "")
            // Markdown formatting
            .replace(Regex("\\*\\*([^*]+)\\*\\*"), "$1")
            .replace(Regex("\\*([^*]+)\\*"), "$1")
            .replace(Regex("#+\\s*"), "")
            // Remove list bullet points without stripping inner hyphens like high-priority
            .replace(Regex("(?m)^\\s*[•*\\-–—]\\s*"), "")
            .replace(Regex("[•–—]"), " ")
            // Strip emojis
            .replace(Regex("[\\p{So}\\p{Cn}]"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun createRecognitionListener(): RecognitionListener {
        return object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                _voiceState.value = VoiceState.LISTENING
                _errorMessage.value = null
            }

            override fun onBeginningOfSpeech() {
                _voiceState.value = VoiceState.LISTENING
            }

            override fun onRmsChanged(rmsdB: Float) {
                // Normalize rmsdB (typically -2 to 10) to 0.0f..1.0f for audio visualizer
                val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                _soundLevel.value = normalized
            }

            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                _voiceState.value = VoiceState.PROCESSING
                _soundLevel.value = 0f
            }

            override fun onError(error: Int) {
                _soundLevel.value = 0f
                val message = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH -> "No speech recognized. Tap to speak again."
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected. Tap to speak."
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission required."
                    SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network unavailable for speech service."
                    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Speech engine busy. Tap mic to retry."
                    SpeechRecognizer.ERROR_CLIENT -> "Speech recognition cancelled."
                    else -> "Voice recognition error (code $error). Tap to retry."
                }
                // Do not mark as error if it was a graceful client cancel
                if (error != SpeechRecognizer.ERROR_CLIENT) {
                    _errorMessage.value = message
                    _voiceState.value = VoiceState.ERROR
                } else {
                    _voiceState.value = VoiceState.IDLE
                }
            }

            override fun onResults(results: Bundle?) {
                _soundLevel.value = 0f
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    _recognizedText.value = matches[0]
                }
                _voiceState.value = VoiceState.IDLE
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    _recognizedText.value = matches[0]
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        }
    }

    /**
     * Release all hardware and audio resources cleanly.
     */
    fun shutdown() {
        mainHandler.post {
            try {
                speechRecognizer?.destroy()
                speechRecognizer = null
            } catch (_: Exception) {}

            try {
                textToSpeech?.stop()
                textToSpeech?.shutdown()
                textToSpeech = null
            } catch (_: Exception) {}
        }
    }
}
