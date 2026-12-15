package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.SoundPool
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import androidx.annotation.RawRes
import com.example.R
import com.example.domain.model.ParentSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

class AudioEngine(context: Context) {

    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mainHandler = Handler(Looper.getMainLooper())

    private val soundPool: SoundPool
    private val soundMap = ConcurrentHashMap<String, Int>()
    private val loadedSoundIds: MutableSet<Int> = ConcurrentHashMap.newKeySet()
    @Volatile
    private var activeSfxStreamId: Int = 0
    @Volatile
    private var isReleased = false

    private var tts: TextToSpeech? = null
    private var ttsInitializing = false
    private var ttsReady = false
    private var pendingSpeech: Triple<String, Locale, (() -> Unit)?>? = null
    private val cachedVoices = ConcurrentHashMap<String, Voice>()
    @Volatile
    private var voicesScanned = false
    @Volatile
    private var activeUtteranceId: String? = null
    @Volatile
    private var onUtteranceDoneCallback: (() -> Unit)? = null

    private var currentSettings = ParentSettings()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val englishLocale = Locale.US
    private val hindiLocale = Locale("hi", "IN")

    private val speechAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()

    private val focusChangeListener = AudioManager.OnAudioFocusChangeListener { change ->
        if (change == AudioManager.AUDIOFOCUS_LOSS || change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) {
            stopSpeaking()
        }
    }

    private var focusRequest: AudioFocusRequest? = null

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

        // Preload SoundPool WAV assets off the main thread so Home screen renders immediately
        ioScope.launch {
            if (isReleased) return@launch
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

            preloadSound("car_horn", R.raw.sfx_car_horn)
            preloadSound("bus_honk", R.raw.sfx_bus_honk)
            preloadSound("bicycle_bell", R.raw.sfx_bicycle_bell)
            preloadSound("train_whistle", R.raw.sfx_train_whistle)
            preloadSound("aeroplane", R.raw.sfx_aeroplane)
            preloadSound("boat", R.raw.sfx_boat)
            preloadSound("gentle_siren", R.raw.sfx_gentle_siren)
        }

        // Defer TTS binder setup past first Choreographer frame so Home renders with zero hitch
        mainHandler.postDelayed({
            if (!isReleased && tts == null && !ttsInitializing) {
                initTts()
            }
        }, 140L)
    }

    private fun preloadSound(key: String, @RawRes resId: Int) {
        val id = soundPool.load(appContext, resId, 1)
        soundMap[key] = id
    }

    private fun initTts() {
        if (isReleased || tts != null || ttsInitializing) return
        ttsInitializing = true
        tts = TextToSpeech(appContext) { status ->
            ttsInitializing = false
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true
                tts?.setAudioAttributes(speechAttributes)
                tts?.setPitch(1.06f)
                tts?.setSpeechRate(currentSettings.speechSpeed.rate)
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _isSpeaking.value = true
                    }

                    override fun onDone(utteranceId: String?) {
                        _isSpeaking.value = false
                        abandonAudioFocus()
                        if (utteranceId != null && utteranceId == activeUtteranceId) {
                            val cb = onUtteranceDoneCallback
                            onUtteranceDoneCallback = null
                            if (cb != null) {
                                mainHandler.post { cb() }
                            }
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _isSpeaking.value = false
                        onUtteranceDoneCallback = null
                        abandonAudioFocus()
                    }
                })
                // Warm voice cache off the tap hot path
                ioScope.launch {
                    tts?.let { engine ->
                        cacheVoicesIfNeeded(engine)
                    }
                }
                pendingSpeech?.let { (text, locale, onDone) ->
                    pendingSpeech = null
                    speakInternal(text, locale, onDone)
                }
            }
        }
    }

    private fun masterVolumeScale(): Float =
        (currentSettings.audioVolumePercent / 100f).coerceIn(0f, 1f)

    private fun requestTransientFocus(): Boolean {
        val am = audioManager ?: return true
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val req = focusRequest ?: AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(speechAttributes)
                .setOnAudioFocusChangeListener(focusChangeListener)
                .build()
                .also { focusRequest = it }
            am.requestAudioFocus(req) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        } else {
            @Suppress("DEPRECATION")
            am.requestAudioFocus(
                focusChangeListener,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
            ) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        }
    }

    private fun abandonAudioFocus() {
        val am = audioManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            focusRequest?.let { req -> runCatching { am.abandonAudioFocusRequest(req) } }
        } else {
            @Suppress("DEPRECATION")
            runCatching { am.abandonAudioFocus(focusChangeListener) }
        }
    }

    fun updateSettings(settings: ParentSettings) {
        currentSettings = settings
        tts?.setSpeechRate(settings.speechSpeed.rate)
        if (!settings.voiceEnabled || settings.audioVolumePercent <= 0) {
            stopSpeaking()
        }
    }

    fun playTap() = playSfx("tap", 0.65f, stopPreviousSfx = false)

    fun playNext() = playSfx("next", 0.70f, stopPreviousSfx = false)

    fun playStar() = playSfx("star", 0.85f, stopPreviousSfx = false)

    fun playCelebrate() = playSfx("celebrate", 0.88f, stopPreviousSfx = false)

    fun playGentleHint() = playSfx("hint", 0.70f, stopPreviousSfx = false)

    fun playAnimalSound(animalKey: String?) {
        if (animalKey == null) return
        val normalized = when (animalKey) {
            "tiger" -> "lion"
            "parrot", "peacock", "duck", "owl" -> "bird"
            else -> animalKey
        }
        if (soundMap.containsKey(normalized)) {
            playSfx(normalized, 0.88f, stopPreviousSfx = true)
        }
    }

    fun playVehicleSound(vehicleSfxKey: String?) {
        if (vehicleSfxKey == null) return
        val normalized = when (vehicleSfxKey) {
            "car", "auto_rickshaw" -> "car_horn"
            "bus", "truck" -> "bus_honk"
            "bicycle" -> "bicycle_bell"
            "motorcycle" -> "bus_honk"
            "ambulance", "fire_truck" -> "gentle_siren"
            "aeroplane", "helicopter", "hot_air_balloon" -> "aeroplane"
            "boat", "ship", "submarine" -> "boat"
            "train", "metro" -> "train_whistle"
            else -> vehicleSfxKey
        }
        if (soundMap.containsKey(normalized)) {
            stopSpeakingOnly()
            requestTransientFocus()
            playSfx(normalized, 0.75f, stopPreviousSfx = true)
        }
    }

    private fun playSfx(key: String, volume: Float, stopPreviousSfx: Boolean) {
        if (!currentSettings.soundEffectsEnabled) return
        val scaledVol = (volume * masterVolumeScale()).coerceIn(0f, 1f)
        if (scaledVol <= 0.005f) return
        val soundId = soundMap[key] ?: return
        if (loadedSoundIds.contains(soundId)) {
            if (stopPreviousSfx && activeSfxStreamId != 0) {
                runCatching { soundPool.stop(activeSfxStreamId) }
            }
            val streamId = soundPool.play(soundId, scaledVol, scaledVol, 1, 0, 1.0f)
            if (stopPreviousSfx && streamId != 0) {
                activeSfxStreamId = streamId
            }
        }
    }

    fun speakEnglish(text: String) {
        if (!currentSettings.voiceEnabled || currentSettings.audioVolumePercent <= 0 || text.isBlank()) return
        speakInternal(text, englishLocale, null)
    }

    fun speakEnglishWithCallback(text: String, onDone: () -> Unit) {
        if (!currentSettings.voiceEnabled || currentSettings.audioVolumePercent <= 0 || text.isBlank()) {
            onDone()
            return
        }
        speakInternal(text, englishLocale, onDone)
    }

    fun speakHindi(text: String) {
        if (!currentSettings.voiceEnabled || !currentSettings.hindiPromptEnabled || currentSettings.audioVolumePercent <= 0 || text.isBlank()) return
        speakInternal(text, hindiLocale, null)
    }

    fun speakHindiAlwaysIfVoiceOn(text: String) {
        if (!currentSettings.voiceEnabled || currentSettings.audioVolumePercent <= 0 || text.isBlank()) return
        speakInternal(text, hindiLocale, null)
    }

    fun speakHindiWithCallback(text: String, onDone: () -> Unit) {
        if (!currentSettings.voiceEnabled || currentSettings.audioVolumePercent <= 0 || text.isBlank()) {
            onDone()
            return
        }
        speakInternal(text, hindiLocale, onDone)
    }

    private fun stopSpeakingOnly() {
        pendingSpeech = null
        activeUtteranceId = null
        onUtteranceDoneCallback = null
        _isSpeaking.value = false
        runCatching { tts?.stop() }
    }

    private fun speakInternal(text: String, locale: Locale, onDone: (() -> Unit)?) {
        if (isReleased) {
            onDone?.invoke()
            return
        }
        if (tts == null && !ttsInitializing) {
            pendingSpeech = Triple(text, locale, onDone)
            initTts()
            return
        }
        val engine = tts ?: run {
            pendingSpeech = Triple(text, locale, onDone)
            return
        }
        if (!ttsReady) {
            pendingSpeech = Triple(text, locale, onDone)
            return
        }
        if (activeSfxStreamId != 0) {
            runCatching { soundPool.stop(activeSfxStreamId) }
            activeSfxStreamId = 0
        }
        requestTransientFocus()
        onUtteranceDoneCallback = null
        runCatching { engine.stop() }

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
        val utteranceId = "lg_${System.currentTimeMillis()}"
        activeUtteranceId = utteranceId
        onUtteranceDoneCallback = onDone
        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, masterVolumeScale())
        }
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
    }

    private fun cacheVoicesIfNeeded(engine: TextToSpeech) {
        if (voicesScanned) return
        val voices = runCatching { engine.voices }.getOrNull() ?: return
        voicesScanned = true
        listOf(englishLocale, hindiLocale).forEach { locale ->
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
                cachedVoices[locale.language] = bestVoice
            }
        }
    }

    private fun selectBestVoiceForLocale(engine: TextToSpeech, locale: Locale) {
        cacheVoicesIfNeeded(engine)
        cachedVoices[locale.language]?.let { best ->
            if (engine.voice?.name != best.name) {
                engine.voice = best
            }
        }
    }

    fun stopSpeaking() {
        stopSpeakingOnly()
        if (activeSfxStreamId != 0) {
            runCatching { soundPool.stop(activeSfxStreamId) }
            activeSfxStreamId = 0
        }
        abandonAudioFocus()
    }

    fun release() {
        isReleased = true
        mainHandler.removeCallbacksAndMessages(null)
        ioScope.cancel()
        stopSpeaking()
        runCatching { tts?.shutdown() }
        tts = null
        ttsReady = false
        runCatching { soundPool.release() }
        soundMap.clear()
        loadedSoundIds.clear()
    }
}
