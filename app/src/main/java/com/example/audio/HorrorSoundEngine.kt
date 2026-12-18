package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import com.example.data.GameLanguage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

class HorrorSoundEngine(context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050

    @Volatile
    var soundEnabled: Boolean = true
        set(value) {
            field = value
            if (!value) {
                stopAllLoops()
                tts?.stop()
            }
        }

    @Volatile
    private var musicPitchMultiplier: Float = 1.0f

    private var sirenJob: Job? = null
    private var musicJob: Job? = null
    private var elevatorHumJob: Job? = null

    private var tts: TextToSpeech? = null
    @Volatile
    private var ttsReady = false
    private var currentLanguage = GameLanguage.ENGLISH

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true
                applyLanguage(currentLanguage)
            }
        }
    }

    fun setLanguage(language: GameLanguage) {
        currentLanguage = language
        if (ttsReady) {
            applyLanguage(language)
        }
    }

    private fun applyLanguage(language: GameLanguage) {
        val locale = when (language) {
            GameLanguage.ENGLISH -> Locale.US
            GameLanguage.FRENCH -> Locale.FRANCE
            GameLanguage.GERMAN -> Locale.GERMANY
        }
        tts?.language = locale
        tts?.setPitch(0.86f)
        tts?.setSpeechRate(0.95f)
    }

    fun speak(text: String, pitch: Float = 0.85f, rate: Float = 0.95f) {
        if (!soundEnabled || !ttsReady) return
        tts?.setPitch(pitch)
        tts?.setSpeechRate(rate)
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "bunker_tts_${System.currentTimeMillis()}")
    }

    fun stopSpeech() {
        tts?.stop()
    }

    fun playWakeUpDrone() = playOneShot(2.8f) { t, dur ->
        val env = sin((t / dur) * PI).toFloat()
        val drone = sin(2.0 * PI * 58.0 * t) * 0.4 + sin(2.0 * PI * 87.0 * t) * 0.25
        (drone * env * 0.45).toFloat()
    }

    fun playHorrorFilmCue() = playOneShot(2.8f) { t, dur ->
        val env = (1f - t / dur).coerceIn(0f, 1f)
        val bass = sin(2.0 * PI * 65.0 * t) * 0.45
        val screech = if (t > 1.2f) {
            val sEnv = exp(-((t - 1.2f) * 3.0f).toDouble())
            sin(2.0 * PI * (680.0 + sin(t * 24.0) * 45.0) * t) * 0.35 * sEnv
        } else 0.0
        ((bass * env + screech) * 0.5).toFloat()
    }

    fun playTvStatic(durationSec: Float = 1.9f) = playOneShot(durationSec) { t, _ ->
        val noise = (Random.nextFloat() * 2f - 1f) * 0.28f
        val hum = sin(2.0 * PI * 120.0 * t).toFloat() * 0.12f
        val whine = sin(2.0 * PI * 3200.0 * t).toFloat() * 0.06f
        noise + hum + whine
    }

    fun playButtonClick() = playOneShot(0.14f) { t, dur ->
        val env = exp((-t / (dur * 0.35f)).toDouble()).toFloat()
        val tone = sin(2.0 * PI * 920.0 * t).toFloat() * 0.4f +
            sin(2.0 * PI * 1450.0 * t).toFloat() * 0.2f
        tone * env
    }

    fun playFlashlightClick() = playOneShot(0.08f) { t, dur ->
        val env = exp((-t / (dur * 0.25f)).toDouble()).toFloat()
        val snap = (Random.nextFloat() * 2f - 1f) * 0.4f + sin(2.0 * PI * 1800.0 * t).toFloat() * 0.35f
        snap * env
    }

    fun playDoorSlide() = playOneShot(0.85f) { t, dur ->
        val env = sin((t / dur) * PI).toFloat()
        val hiss = (Random.nextFloat() * 2f - 1f) * 0.18f
        val servo = sin(2.0 * PI * (95.0 + t * 35.0) * t).toFloat() * 0.25f
        (hiss + servo) * env
    }

    fun playElevatorDing(high: Boolean = true) = playOneShot(0.45f) { t, _ ->
        val freq = if (high) 880.0 else 660.0
        val env = exp((-t * 5.5f).toDouble()).toFloat()
        (sin(2.0 * PI * freq * t) * 0.4 + sin(2.0 * PI * freq * 2.0 * t) * 0.15).toFloat() * env
    }

    fun playPowerPump(percent: Int) = playOneShot(0.24f) { t, dur ->
        val baseFreq = 90.0 + (percent * 3.4)
        val env = sin((t / dur) * PI).toFloat()
        (sin(2.0 * PI * baseFreq * t) * 0.4 + sin(2.0 * PI * baseFreq * 1.5 * t) * 0.2).toFloat() * env
    }

    fun playBsodGlitch() = playOneShot(0.55f) { t, dur ->
        val env = (1f - t / dur).coerceIn(0f, 1f)
        val step = ((t * 18).toInt() % 3)
        val freq = when (step) {
            0 -> 440.0
            1 -> 210.0
            else -> 890.0
        }
        val sq = if (sin(2.0 * PI * freq * t) >= 0) 0.35f else -0.35f
        sq * env
    }

    fun playElevatorCrash() = playOneShot(1.6f) { t, dur ->
        val env = exp((-t * 2.4f).toDouble()).toFloat()
        val bang = (Random.nextFloat() * 2f - 1f) * 0.65f
        val crunch = sin(2.0 * PI * (72.0 - t * 25.0) * t).toFloat() * 0.5f
        val spark = if (t > 0.3f && ((t * 20).toInt() % 2 == 0)) (Random.nextFloat() * 2f - 1f) * 0.25f else 0f
        ((bang + crunch) * env + spark).coerceIn(-0.95f, 0.95f) * (1f - t / dur).coerceIn(0f, 1f)
    }

    fun playMonsterRoar() = playOneShot(1.2f) { t, dur ->
        val env = sin((t / dur) * PI).toFloat()
        val mod = sin(2.0 * PI * 14.0 * t)
        val growl = sin(2.0 * PI * (78.0 + mod * 22.0) * t).toFloat() * 0.5f
        val breath = (Random.nextFloat() * 2f - 1f) * 0.28f
        (growl + breath) * env
    }

    fun playExplosion() = playOneShot(2.0f) { t, _ ->
        val env = exp((-t * 1.9f).toDouble()).toFloat()
        val rumble = sin(2.0 * PI * 42.0 * t).toFloat() * 0.55f
        val blast = (Random.nextFloat() * 2f - 1f) * 0.6f
        (rumble + blast).coerceIn(-0.95f, 0.95f) * env
    }

    fun startNuclearSiren() {
        if (!soundEnabled || sirenJob?.isActive == true) return
        sirenJob = scope.launch {
            playStreamLoop { phaseSec ->
                val cycle = (phaseSec % 1.8) / 1.8
                val freq = if (cycle < 0.5) 520.0 + cycle * 2.0 * 440.0 else 960.0 - (cycle - 0.5) * 2.0 * 440.0
                (sin(2.0 * PI * freq * phaseSec) * 0.28).toFloat()
            }
        }
    }

    fun stopNuclearSiren() {
        sirenJob?.cancel()
        sirenJob = null
    }

    fun startElevatorRumble() {
        if (!soundEnabled || elevatorHumJob?.isActive == true) return
        elevatorHumJob = scope.launch {
            playStreamLoop { phaseSec ->
                val rumble = sin(2.0 * PI * 54.0 * phaseSec) * 0.22 +
                    sin(2.0 * PI * 81.0 * phaseSec) * 0.12
                val rattle = (Random.nextFloat() * 2f - 1f) * 0.05f
                (rumble + rattle).toFloat()
            }
        }
    }

    fun stopElevatorRumble() {
        elevatorHumJob?.cancel()
        elevatorHumJob = null
    }

    fun startLevelRunMusic() {
        musicPitchMultiplier = 1.0f
        if (!soundEnabled || musicJob?.isActive == true) return
        musicJob = scope.launch {
            val bufSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(2048)
            val track = createStreamTrack(bufSize) ?: return@launch
            val pcm = ShortArray(1024)
            var songTime = 0.0
            val dt = 1.0 / sampleRate
            // High-intensity 156 BPM darksynth / industrial chase track
            val bassNotes = doubleArrayOf(55.0, 55.0, 65.41, 55.0, 73.42, 65.41, 61.74, 55.0)
            val leadNotes = doubleArrayOf(220.0, 261.63, 329.63, 293.66, 349.23, 329.63, 261.63, 246.94)
            try {
                track.play()
                while (isActive && soundEnabled) {
                    val pitch = musicPitchMultiplier.coerceIn(0.45f, 1.1f)
                    for (i in pcm.indices) {
                        songTime += dt * pitch
                        val beatPos = songTime * (156.0 / 60.0)
                        val beatFrac = beatPos - beatPos.toInt()
                        val step8 = ((beatPos * 2.0).toInt()) % 8

                        // Driving kick on every beat
                        val kickEnv = exp(-beatFrac * 12.0)
                        val kick = sin(2.0 * PI * (120.0 * exp(-beatFrac * 8.0) + 42.0) * beatFrac) * kickEnv * 0.42

                        // Offbeat hi-hat
                        val hatEnv = if (beatFrac > 0.5) exp(-(beatFrac - 0.5) * 28.0) else 0.0
                        val hat = (Random.nextFloat() * 2f - 1f) * hatEnv * 0.14

                        // Saw-ish pulsing bass
                        val bFreq = bassNotes[step8]
                        val bassPhase = (songTime * bFreq) % 1.0
                        val bass = (bassPhase * 2.0 - 1.0) * 0.22 * (1.0 - beatFrac * 0.35)

                        // Urgent arpeggiated synth lead
                        val lFreq = leadNotes[step8] * (if (((beatPos.toInt() / 4) % 2) == 1) 1.5 else 1.0)
                        val leadSq = if (sin(2.0 * PI * lFreq * songTime) >= 0) 1.0 else -1.0
                        val lead = leadSq * 0.14 * exp(-((songTime * (156.0 / 30.0)) % 1.0) * 3.0)

                        val mix = ((kick + hat + bass + lead) * 0.72).coerceIn(-0.95, 0.95)
                        pcm[i] = (mix * Short.MAX_VALUE).toInt().toShort()
                    }
                    track.write(pcm, 0, pcm.size)
                }
            } finally {
                runCatching {
                    track.stop()
                    track.release()
                }
            }
        }
    }

    fun setMusicPitchMultiplier(multiplier: Float) {
        musicPitchMultiplier = multiplier
    }

    fun stopMusic() {
        musicJob?.cancel()
        musicJob = null
        musicPitchMultiplier = 1.0f
    }

    fun stopAllLoops() {
        stopNuclearSiren()
        stopElevatorRumble()
        stopMusic()
    }

    fun release() {
        stopAllLoops()
        tts?.stop()
        tts?.shutdown()
        tts = null
    }

    private fun playOneShot(durationSec: Float, generator: (t: Float, dur: Float) -> Float) {
        if (!soundEnabled) return
        scope.launch {
            val totalSamples = (durationSec * sampleRate).toInt().coerceAtLeast(128)
            val pcm = ShortArray(totalSamples)
            for (i in 0 until totalSamples) {
                val t = i.toFloat() / sampleRate
                val sample = generator(t, durationSec).coerceIn(-0.95f, 0.95f)
                pcm[i] = (sample * Short.MAX_VALUE).toInt().toShort()
            }
            val byteSize = pcm.size * 2
            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(byteSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
            }.getOrNull() ?: return@launch

            try {
                track.write(pcm, 0, pcm.size)
                track.play()
                kotlinx.coroutines.delay((durationSec * 1000L).toLong() + 120L)
            } finally {
                runCatching {
                    track.stop()
                    track.release()
                }
            }
        }
    }

    private suspend fun playStreamLoop(sampleFn: (phaseSec: Double) -> Float) {
        val bufSize = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(2048)
        val track = createStreamTrack(bufSize) ?: return
        val pcm = ShortArray(1024)
        var t = 0.0
        val dt = 1.0 / sampleRate
        try {
            track.play()
            while (kotlinx.coroutines.currentCoroutineContext().isActive && soundEnabled) {
                for (i in pcm.indices) {
                    val sample = sampleFn(t).coerceIn(-0.95f, 0.95f)
                    pcm[i] = (sample * Short.MAX_VALUE).toInt().toShort()
                    t += dt
                }
                track.write(pcm, 0, pcm.size)
            }
        } finally {
            runCatching {
                track.stop()
                track.release()
            }
        }
    }

    private fun createStreamTrack(bufSize: Int): AudioTrack? = runCatching {
        AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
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
            .setBufferSizeInBytes(bufSize)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
    }.getOrNull()
}
