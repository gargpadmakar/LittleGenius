package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import androidx.annotation.RawRes
import com.example.R
import com.example.domain.model.ParentSettings
import com.example.domain.model.SpeechSpeed
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class AudioEngine(context: Context) {

    private val appContext = context.applicationContext

    private val soundPool: SoundPool
    private val soundMap = mutableMapOf<String, Int>()
    private val loadedSoundIds = mutableSetOf<Int>()

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var pendingSpeech: Pair<String, Locale>? = null

    private var currentSettings = ParentSettings()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val englishLocale = Locale.US
    private val hindiLocale = Locale("hi", "IN")

    init {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(attrs)
            .build()

        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                loadedSoundIds.add(sampleId)
            }
        }

        preloadSound("tap", R.raw.sfx_tap)
        preloadSound("next", R.raw.sfx_next)
        preloadSound("star", R.raw.sfx_star)
        preloadSound("celebrate", R.raw.sfx_celebrate)
        preloadSound("hint", R.raw.sfx_gentle_hint)
        preloadSound("lion", R.raw.sfx_lion)
        preloadSound("elephant", R.raw.sfx_elephant)
        preloadSound("cat", R.raw.sfx_cat)
        preloadSound("dog", R.raw.sfx_dog)
        preloadSound("cow", R.raw.sfx_cow)
        preloadSound("monkey", R.raw.sfx_monkey)
        preloadSound("rabbit", R.raw.sfx_rabbit)
        preloadSound("bird", R.raw.sfx_bird)

        initTts()
    }

    private fun preloadSound(key: String, @RawRes resId: Int) {
        val id = soundPool.load(appContext, resId, 1)
        soundMap[key] = id
    }

    private fun initTts() {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true
                tts?.setPitch(1.06f)
                tts?.setSpeechRate(currentSettings.speechSpeed.rate)
                tts?.setOnUtteranceProgressListener(object : android.speech.tts.UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _isSpeaking.value = true
                    }

                    override fun onDone(utteranceId: String?) {
                        _isSpeaking.value = false
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _isSpeaking.value = false
                    }
                })
                pendingSpeech?.let { (text, locale) ->
                    pendingSpeech = null
                    speakInternal(text, locale)
                }
            }
        }
    }

    fun updateSettings(settings: ParentSettings) {
        currentSettings = settings
        tts?.setSpeechRate(settings.speechSpeed.rate)
        if (!settings.voiceEnabled) {
            stopSpeaking()
        }
    }

    fun playTap() = playSfx("tap", 0.7f)

    fun playNext() = playSfx("next", 0.75f)

    fun playStar() = playSfx("star", 0.9f)

    fun playCelebrate() = playSfx("celebrate", 0.95f)

    fun playGentleHint() = playSfx("hint", 0.75f)

    fun playAnimalSound(animalKey: String?) {
        if (animalKey == null) return
        val normalized = when (animalKey) {
            "tiger" -> "lion"
            "parrot", "peacock", "duck", "owl" -> "bird"
            else -> animalKey
        }
        if (soundMap.containsKey(normalized)) {
            playSfx(normalized, 0.95f)
        }
    }

    private fun playSfx(key: String, volume: Float) {
        if (!currentSettings.soundEffectsEnabled) return
        val soundId = soundMap[key] ?: return
        if (loadedSoundIds.contains(soundId)) {
            soundPool.play(soundId, volume, volume, 1, 0, 1.0f)
        }
    }

    fun speakEnglish(text: String) {
        if (!currentSettings.voiceEnabled || text.isBlank()) return
        speakInternal(text, englishLocale)
    }

    fun speakHindi(text: String) {
        if (!currentSettings.voiceEnabled || !currentSettings.hindiPromptEnabled || text.isBlank()) return
        speakInternal(text, hindiLocale)
    }

    fun speakHindiAlwaysIfVoiceOn(text: String) {
        if (!currentSettings.voiceEnabled || text.isBlank()) return
        speakInternal(text, hindiLocale)
    }

    private fun speakInternal(text: String, locale: Locale) {
        val engine = tts ?: return
        if (!ttsReady) {
            pendingSpeech = text to locale
            return
        }
        val langResult = engine.setLanguage(locale)
        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            if (locale.language == "hi") {
                engine.setLanguage(Locale("en", "IN"))
            } else {
                engine.setLanguage(Locale.US)
            }
        } else {
            selectBestVoiceForLocale(engine, locale)
        }
        engine.setPitch(1.06f)
        engine.setSpeechRate(currentSettings.speechSpeed.rate)
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "lg_${System.currentTimeMillis()}")
    }

    private fun selectBestVoiceForLocale(engine: TextToSpeech, locale: Locale) {
        val voices = runCatching { engine.voices }.getOrNull() ?: return
        val bestVoice = voices
            .asSequence()
            .filter { it.locale.language == locale.language }
            .filter { !it.isNetworkConnectionRequired }
            .maxWithOrNull(
                compareBy<Voice>(
                    { it.locale.country == locale.country },
                    { it.quality }
                )
            )
        if (bestVoice != null) {
            engine.voice = bestVoice
        }
    }

    fun stopSpeaking() {
        pendingSpeech = null
        _isSpeaking.value = false
        runCatching { tts?.stop() }
    }

    fun release() {
        stopSpeaking()
        runCatching { tts?.shutdown() }
        tts = null
        ttsReady = false
        runCatching { soundPool.release() }
        soundMap.clear()
        loadedSoundIds.clear()
    }
}
