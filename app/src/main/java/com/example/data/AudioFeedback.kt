package com.example.data

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

class SoundAndSpeechHelper(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var tts: TextToSpeech? = null
    private var isTtsReady = false

    @Volatile
    private var activeSpeechDone: (() -> Unit)? = null

    init {
        try {
            tts = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    isTtsReady = true
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {}
                        override fun onDone(utteranceId: String?) {
                            activeSpeechDone?.invoke()
                            activeSpeechDone = null
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            activeSpeechDone?.invoke()
                            activeSpeechDone = null
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            activeSpeechDone?.invoke()
                            activeSpeechDone = null
                        }
                    })
                } else {
                    Log.w("KidSparkAudio", "TextToSpeech init status=$status")
                }
            }
        } catch (e: Exception) {
            Log.w("KidSparkAudio", "TextToSpeech unavailable", e)
        }
    }

    fun speak(
        text: String,
        language: Language,
        enabled: Boolean,
        onComplete: (() -> Unit)? = null
    ) {
        if (!enabled || !isTtsReady || text.isBlank()) {
            onComplete?.invoke()
            return
        }
        val clean = text
            .replace(Regex("[*_#`]+"), "")
            .replace(Regex("[\\uD83C-\\uDBFF\\uDC00-\\uDFFF]+"), "")
            .trim()
        if (clean.isEmpty()) {
            onComplete?.invoke()
            return
        }
        val locale = if (language == Language.HI) Locale("hi", "IN") else Locale.US
        try {
            val langResult = tts?.setLanguage(locale)
            if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.setLanguage(Locale.US)
            }
            tts?.setSpeechRate(if (language == Language.HI) 0.94f else 0.98f)
            tts?.setPitch(1.08f)
            activeSpeechDone = onComplete
            tts?.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "kidspark_${System.currentTimeMillis()}")
        } catch (e: Exception) {
            Log.w("KidSparkAudio", "Failed to speak text", e)
            onComplete?.invoke()
        }
    }

    fun stopSpeaking() {
        activeSpeechDone = null
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
    }

    fun playTone(frequencyHz: Double, durationMs: Int = 220, enabled: Boolean = true) {
        if (!enabled) return
        scope.launch {
            try {
                val sampleRate = 22050
                val numSamples = (sampleRate * (durationMs / 1000.0)).toInt().coerceAtLeast(1)
                val samples = ShortArray(numSamples)
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val envelope = when {
                        i < numSamples * 0.08 -> i / (numSamples * 0.08)
                        i > numSamples * 0.7 -> (numSamples - i) / (numSamples * 0.3)
                        else -> 1.0
                    }
                    val wave = sin(2.0 * PI * frequencyHz * t) * 0.65 +
                        sin(4.0 * PI * frequencyHz * t) * 0.2
                    samples[i] = (wave * envelope * 24000).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(samples.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(samples, 0, samples.size)
                track.play()
                Thread.sleep(durationMs.toLong() + 40L)
                track.stop()
                track.release()
            } catch (e: Exception) {
                Log.w("KidSparkAudio", "Tone playback failed", e)
            }
        }
    }

    fun playSuccessChime(enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            playTone(523.25, 110, true)
            Thread.sleep(100)
            playTone(659.25, 110, true)
            Thread.sleep(100)
            playTone(783.99, 180, true)
        }
    }

    fun playWrongBuzz(enabled: Boolean) {
        if (!enabled) return
        playTone(230.0, 210, true)
    }

    fun release() {
        stopSpeaking()
        try {
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
    }
}
