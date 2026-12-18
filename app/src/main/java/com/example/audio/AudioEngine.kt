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
    @Volatile
    private var speechSequenceToken: Long = 0L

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
                tts?.setPitch(1.04f)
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
        speechSequenceToken++
        speakInternal(text, englishLocale, null)
    }

    fun speakEnglishWithCallback(text: String, onDone: () -> Unit) {
        if (!currentSettings.voiceEnabled || currentSettings.audioVolumePercent <= 0 || text.isBlank()) {
            onDone()
            return
        }
        speechSequenceToken++
        speakInternal(text, englishLocale, onDone)
    }

    fun speakHindi(text: String) {
        if (!currentSettings.voiceEnabled || !currentSettings.hindiPromptEnabled || currentSettings.audioVolumePercent <= 0 || text.isBlank()) return
        speechSequenceToken++
        speakInternal(normalizeHindiSpeechText(text), hindiLocale, null)
    }

    fun speakHindiAlwaysIfVoiceOn(text: String) {
        if (!currentSettings.voiceEnabled || currentSettings.audioVolumePercent <= 0 || text.isBlank()) return
        speechSequenceToken++
        speakInternal(normalizeHindiSpeechText(text), hindiLocale, null)
    }

    fun speakHindiWithCallback(text: String, onDone: () -> Unit) {
        if (!currentSettings.voiceEnabled || currentSettings.audioVolumePercent <= 0 || text.isBlank()) {
            onDone()
            return
        }
        speechSequenceToken++
        speakInternal(normalizeHindiSpeechText(text), hindiLocale, onDone)
    }

    fun speakAuto(text: String) {
        if (text.any { it in '\u0900'..'\u097F' }) {
            speakHindiAlwaysIfVoiceOn(text)
        } else {
            speakEnglish(text)
        }
    }

    fun speakBilingual(
        englishText: String,
        hindiText: String,
        requireHindiPromptSetting: Boolean = true,
        onDone: (() -> Unit)? = null
    ) {
        if (!currentSettings.voiceEnabled || currentSettings.audioVolumePercent <= 0) {
            onDone?.invoke()
            return
        }
        val cleanHindi = normalizeHindiSpeechText(hindiText)
        val shouldSpeakHindi = cleanHindi.isNotBlank() &&
            (!requireHindiPromptSetting || currentSettings.hindiPromptEnabled)
        if (!shouldSpeakHindi) {
            if (englishText.isNotBlank()) {
                speechSequenceToken++
                speakInternal(englishText, englishLocale, onDone)
            } else {
                onDone?.invoke()
            }
            return
        }
        if (englishText.isBlank()) {
            speechSequenceToken++
            speakInternal(cleanHindi, hindiLocale, onDone)
            return
        }
        val token = ++speechSequenceToken
        speakInternal(englishText, englishLocale) {
            if (!isReleased && speechSequenceToken == token) {
                mainHandler.postDelayed({
                    if (!isReleased && speechSequenceToken == token) {
                        speakInternal(cleanHindi, hindiLocale, onDone)
                    }
                }, 160L)
            }
        }
    }

    private fun stopSpeakingOnly() {
        speechSequenceToken++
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

        var spokenText = text
        val isHindiRequest = locale.language == "hi"
        val langResult = engine.setLanguage(locale)
        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            if (isHindiRequest) {
                val genericHindi = Locale("hi")
                val genericResult = engine.setLanguage(genericHindi)
                val cachedHindi = findBestVoiceForLocale(engine, genericHindi)
                if ((genericResult == TextToSpeech.LANG_MISSING_DATA || genericResult == TextToSpeech.LANG_NOT_SUPPORTED) && cachedHindi == null) {
                    // Device has no Hindi TTS voice installed: speak phonetic Hinglish via Indian English voice
                    // rather than feeding silent or garbled Devanagari into an English synthesizer.
                    val enInLocale = Locale("en", "IN")
                    val enInRes = engine.setLanguage(enInLocale)
                    if (enInRes == TextToSpeech.LANG_MISSING_DATA || enInRes == TextToSpeech.LANG_NOT_SUPPORTED) {
                        engine.setLanguage(Locale.US)
                        selectBestVoiceForLocale(engine, Locale.US)
                    } else {
                        selectBestVoiceForLocale(engine, enInLocale)
                    }
                    spokenText = transliterateDevanagariFallback(text)
                } else {
                    if (cachedHindi != null) {
                        runCatching { engine.voice = cachedHindi }
                    }
                }
            } else {
                engine.setLanguage(Locale.US)
                selectBestVoiceForLocale(engine, Locale.US)
            }
        } else {
            selectBestVoiceForLocale(engine, locale)
        }

        if (isHindiRequest) {
            // Natural neutral pitch and slightly gentler pace prevent clipping on Hindi matras & short words
            engine.setPitch(1.0f)
            engine.setSpeechRate((currentSettings.speechSpeed.rate * 0.88f).coerceIn(0.66f, 1.05f))
        } else {
            engine.setPitch(1.05f)
            engine.setSpeechRate(currentSettings.speechSpeed.rate)
        }

        val utteranceId = "lg_${System.currentTimeMillis()}"
        activeUtteranceId = utteranceId
        onUtteranceDoneCallback = onDone
        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, masterVolumeScale())
        }
        engine.speak(spokenText, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
    }

    private fun isHindiLanguage(lang: String): Boolean =
        lang.equals("hi", ignoreCase = true) || lang.equals("hin", ignoreCase = true)

    private fun cacheVoicesIfNeeded(engine: TextToSpeech) {
        if (voicesScanned && cachedVoices.containsKey("hi") && cachedVoices.containsKey("en")) return
        val voices = runCatching { engine.voices }.getOrNull()
        if (voices.isNullOrEmpty()) return
        voicesScanned = true
        listOf(englishLocale, hindiLocale).forEach { locale ->
            findBestVoiceFromCollection(voices, locale)?.let { bestVoice ->
                cachedVoices[locale.language] = bestVoice
            }
        }
    }

    private fun findBestVoiceFromCollection(voices: Collection<Voice>, locale: Locale): Voice? {
        val wantHindi = isHindiLanguage(locale.language)
        return voices
            .asSequence()
            .filter { voice ->
                val vLang = voice.locale.language
                if (wantHindi) isHindiLanguage(vLang) else vLang.equals(locale.language, ignoreCase = true)
            }
            .maxWithOrNull(
                compareBy<Voice>(
                    { !it.isNetworkConnectionRequired },
                    { it.locale.country.equals(locale.country, ignoreCase = true) },
                    { it.quality }
                )
            )
    }

    private fun findBestVoiceForLocale(engine: TextToSpeech, locale: Locale): Voice? {
        cacheVoicesIfNeeded(engine)
        return cachedVoices[locale.language]
            ?: runCatching { engine.voices }.getOrNull()?.let { findBestVoiceFromCollection(it, locale) }
    }

    private fun selectBestVoiceForLocale(engine: TextToSpeech, locale: Locale) {
        val best = findBestVoiceForLocale(engine, locale)
        if (best != null && engine.voice?.name != best.name) {
            runCatching { engine.voice = best }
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

    companion object {
        internal fun normalizeHindiSpeechText(raw: String): String {
            var cleaned = raw
                .replace("•", ", ")
                .replace("·", ", ")
                .replace("—", ", ")
                .replace("–", ", ")
                .replace("(", ", ")
                .replace(")", " ")
                .replace("\"", "")
                .replace("“", "")
                .replace("”", "")
                .replace("‘", "")
                .replace("’", "")
                .replace(Regex("\\s+"), " ")
                .replace(Regex(",\\s*,"), ",")
                .trim()
            cleaned = cleaned.trimEnd(',', ' ')
            return cleaned
        }

        internal fun transliterateDevanagariFallback(text: String): String {
            val digits = mapOf(
                '०' to "0", '१' to "1", '२' to "2", '३' to "3", '४' to "4",
                '५' to "5", '६' to "6", '७' to "7", '८' to "8", '९' to "9",
                '।' to ".", '॥' to "."
            )
            val vowels = mapOf(
                'अ' to "a", 'आ' to "aa", 'इ' to "i", 'ई' to "ee", 'उ' to "u", 'ऊ' to "oo",
                'ऋ' to "ri", 'ए' to "e", 'ऐ' to "ai", 'ओ' to "o", 'औ' to "au",
                'ऑ' to "aw"
            )
            val matras = mapOf(
                'ा' to "aa", 'ि' to "i", 'ी' to "ee", 'ु' to "u", 'ू' to "oo",
                'ृ' to "ri", 'े' to "e", 'ै' to "ai", 'ो' to "o", 'ौ' to "au",
                'ॉ' to "aw"
            )
            val consonants = mapOf(
                'क' to "k", 'ख' to "kh", 'ग' to "g", 'घ' to "gh", 'ङ' to "ng",
                'च' to "ch", 'छ' to "chh", 'ज' to "j", 'झ' to "jh", 'ञ' to "ny",
                'ट' to "t", 'ठ' to "th", 'ड' to "d", 'ढ' to "dh", 'ण' to "n",
                'त' to "t", 'थ' to "th", 'द' to "d", 'ध' to "dh", 'न' to "n",
                'प' to "p", 'फ' to "ph", 'ब' to "b", 'भ' to "bh", 'म' to "m",
                'य' to "y", 'र' to "r", 'ल' to "l", 'व' to "v",
                'श' to "sh", 'ष' to "sh", 'स' to "s", 'ह' to "h",
                '\u0958' to "q", '\u0959' to "kh", '\u095A' to "gh", '\u095B' to "z",
                '\u095C' to "r", '\u095D' to "rh", '\u095E' to "f", '\u095F' to "y"
            )
            val nuktaOverrides = mapOf(
                'क' to "q", 'ख' to "kh", 'ग' to "gh", 'ज' to "z",
                'ड' to "r", 'ढ' to "rh", 'फ' to "f"
            )
            val sb = StringBuilder(text.length * 2)
            var i = 0
            while (i < text.length) {
                val ch = text[i]
                val next = text.getOrNull(i + 1)
                when {
                    digits.containsKey(ch) -> sb.append(digits[ch])
                    ch == 'ं' || ch == 'ँ' -> sb.append("n")
                    ch == 'ः' -> sb.append("ha")
                    ch == '्' -> Unit
                    vowels.containsKey(ch) -> sb.append(vowels[ch])
                    consonants.containsKey(ch) -> {
                        if (ch == 'क' && next == '्' && text.getOrNull(i + 2) == 'ष') {
                            sb.append("ksh")
                            i += 2
                            val after = text.getOrNull(i + 1)
                            if (after != null && matras.containsKey(after)) {
                                sb.append(matras[after]); i++
                            } else if (after != '्') {
                                sb.append("a")
                            }
                        } else if (ch == 'ज' && next == '्' && text.getOrNull(i + 2) == 'ञ') {
                            sb.append("gy")
                            i += 2
                            val after = text.getOrNull(i + 1)
                            if (after != null && matras.containsKey(after)) {
                                sb.append(matras[after]); i++
                            } else if (after != '्') {
                                sb.append("a")
                            }
                        } else if (next == '़') {
                            sb.append(nuktaOverrides[ch] ?: consonants[ch])
                            i++
                            val afterNukta = text.getOrNull(i + 1)
                            if (afterNukta != null && matras.containsKey(afterNukta)) {
                                sb.append(matras[afterNukta]); i++
                            } else if (afterNukta != '्') {
                                sb.append("a")
                            }
                        } else {
                            sb.append(consonants[ch])
                            if (next != null && matras.containsKey(next)) {
                                sb.append(matras[next])
                                i++
                            } else if (next == '्') {
                                i++
                            } else if (next != null && (next in '\u0900'..'\u097F') && next != '।') {
                                sb.append("a")
                            } else {
                                // Word-initial single consonant or consonant at end of short letter name
                                val prev = text.getOrNull(i - 1)
                                if (prev == null || prev !in '\u0900'..'\u097F') {
                                    sb.append("a")
                                }
                            }
                        }
                    }
                    else -> sb.append(ch)
                }
                i++
            }
            return sb.toString().replace(Regex("\\s+"), " ").trim()
        }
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
