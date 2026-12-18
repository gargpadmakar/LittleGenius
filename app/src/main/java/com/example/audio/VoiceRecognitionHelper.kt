package com.example.audio

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

sealed interface VoiceListenState {
    data object Idle : VoiceListenState
    data object Listening : VoiceListenState
    data class Result(val spokenText: String, val isMatch: Boolean) : VoiceListenState
    data class Error(val friendlyMessage: String) : VoiceListenState
}

/**
 * Privacy-first, strictly on-demand Android SpeechRecognizer helper.
 * - Never listens in the background.
 * - Never records, saves, or uploads raw audio files.
 * - Automatically stops listening on result, error, or dispose.
 */
class VoiceRecognitionHelper(private val context: Context) {

    private val _state = MutableStateFlow<VoiceListenState>(VoiceListenState.Idle)
    val state: StateFlow<VoiceListenState> = _state.asStateFlow()

    private var speechRecognizer: SpeechRecognizer? = null

    fun isAvailable(): Boolean = runCatching {
        SpeechRecognizer.isRecognitionAvailable(context)
    }.getOrDefault(false)

    fun startListening(
        expectedWords: List<String>,
        locale: Locale = Locale.US
    ) {
        if (!isAvailable()) {
            _state.value = VoiceListenState.Error(
                "Voice listening is not ready on this device. Use the colorful tap buttons anytime!"
            )
            return
        }
        stopListening()
        runCatching {
            val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
            speechRecognizer = recognizer
            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    _state.value = VoiceListenState.Listening
                }

                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}

                override fun onError(error: Int) {
                    val msg = when (error) {
                        SpeechRecognizer.ERROR_NO_MATCH,
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
                            "I didn't quite catch that — tap the mic to try again or tap a card!"
                        SpeechRecognizer.ERROR_AUDIO ->
                            "Microphone is busy right now. Try tapping a picture!"
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                            "Microphone permission is needed for spoken practice. You can still play by tapping!"
                        else ->
                            "Let's try again gently, or use the tap buttons!"
                    }
                    _state.value = VoiceListenState.Error(msg)
                    destroyRecognizer()
                }

                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
                    val best = matches.firstOrNull().orEmpty()
                    val matched = matches.any { candidate ->
                        matchesTargetWord(candidate, expectedWords)
                    }
                    _state.value = VoiceListenState.Result(
                        spokenText = best,
                        isMatch = matched
                    )
                    destroyRecognizer()
                }

                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, locale.toLanguageTag())
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
            }
            _state.value = VoiceListenState.Listening
            recognizer.startListening(intent)
        }.onFailure {
            _state.value = VoiceListenState.Error(
                "Spoken practice is unavailable here — tap the colorful buttons to play!"
            )
            destroyRecognizer()
        }
    }

    fun stopListening() {
        runCatching { speechRecognizer?.stopListening() }
        destroyRecognizer()
        if (_state.value is VoiceListenState.Listening) {
            _state.value = VoiceListenState.Idle
        }
    }

    fun resetState() {
        _state.value = VoiceListenState.Idle
    }

    private fun destroyRecognizer() {
        runCatching { speechRecognizer?.destroy() }
        speechRecognizer = null
    }

    companion object {
        fun matchesTargetWord(recognized: String, expectedTargets: List<String>): Boolean {
            val clean = recognized.lowercase(Locale.ROOT)
                .replace(Regex("[^\\p{L}\\p{M}\\p{N}\\s]"), " ")
                .replace(Regex("\\s+"), " ")
                .trim()
            if (clean.isBlank()) return false
            val tokens = clean.split(' ').filter { it.isNotBlank() }
            return expectedTargets.any { rawTarget ->
                val target = rawTarget.lowercase(Locale.ROOT)
                    .replace(Regex("[^\\p{L}\\p{M}\\p{N}\\s]"), " ")
                    .replace(Regex("\\s+"), " ")
                    .trim()
                target.isNotBlank() && (
                    clean == target ||
                        clean.contains(target) ||
                        tokens.any { it == target || (target.length >= 3 && it.startsWith(target)) }
                    )
            }
        }
    }
}
