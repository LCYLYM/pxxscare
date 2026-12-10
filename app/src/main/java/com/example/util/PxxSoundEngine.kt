package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * 纯原生PCM合成音效与安全触觉引擎：
 * - 日常伪装态：清脆电商金币叮当音效
 * - 民俗异变态：子时梆子空心敲门声、低频耳鸣嗡声
 * - 突脸高能态：电影级低频胸腔震击弦音（限幅在安全音量，绝不刺耳伤机）
 */
class PxxSoundEngine(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    var hapticsEnabled: Boolean = true

    private fun vibrator(): Vibrator? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    fun vibrateLight() {
        if (!hapticsEnabled) return
        val vib = vibrator() ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vib.vibrate(VibrationEffect.createOneShot(24L, 70))
        } else {
            @Suppress("DEPRECATION")
            vib.vibrate(24L)
        }
    }

    fun vibrateHeartbeat() {
        if (!hapticsEnabled) return
        val vib = vibrator() ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vib.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 45, 95, 70), intArrayOf(0, 130, 0, 180), -1))
        } else {
            @Suppress("DEPRECATION")
            vib.vibrate(80L)
        }
    }

    fun vibrateJumpscare() {
        if (!hapticsEnabled) return
        val vib = vibrator() ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vib.vibrate(
                VibrationEffect.createWaveform(
                    longArrayOf(0, 90, 45, 130),
                    intArrayOf(0, 220, 0, 255),
                    -1
                )
            )
        } else {
            @Suppress("DEPRECATION")
            vib.vibrate(180L)
        }
    }

    fun playCoinDing() {
        if (!soundEnabled) return
        scope.launch {
            val sampleRate = 22050
            val durationSec = 0.24
            val count = (sampleRate * durationSec).toInt()
            val pcm = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val freq = if (t < 0.08) 1046.5 else 1318.5
                val env = exp(-t * 14.0)
                val sample = sin(2.0 * PI * freq * t) * env * 0.35
                pcm[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
            }
            playPcmBuffer(pcm, sampleRate)
        }
    }

    /** 民间半夜敲门 / 打更空心木梆声（两慢一急：叩... 叩叩） */
    fun playFolkloreKnock() {
        if (!soundEnabled) return
        vibrateHeartbeat()
        scope.launch {
            val sampleRate = 22050
            val durationSec = 0.58
            val count = (sampleRate * durationSec).toInt()
            val pcm = ShortArray(count)
            val hits = listOf(0.02, 0.28, 0.41)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                var v = 0.0
                for (hit in hits) {
                    if (t >= hit) {
                        val dt = t - hit
                        val env = exp(-dt * 42.0)
                        val body = sin(2.0 * PI * 195.0 * dt) * 0.65 + sin(2.0 * PI * 430.0 * dt) * 0.35
                        v += body * env
                    }
                }
                val clamped = (v * 0.48).coerceIn(-0.85, 0.85)
                pcm[i] = (clamped * Short.MAX_VALUE).toInt().toShort()
            }
            playPcmBuffer(pcm, sampleRate)
        }
    }

    /** 电影突脸惊吓音效：低频胸腔共振 + 失谐三全音琴弦擦音（峰值限制在0.65安全音量） */
    fun playJumpscareSting() {
        vibrateJumpscare()
        if (!soundEnabled) return
        scope.launch {
            val sampleRate = 22050
            val durationSec = 0.62
            val count = (sampleRate * durationSec).toInt()
            val pcm = ShortArray(count)
            val rng = Random(4404)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val attack = (t / 0.015).coerceAtMost(1.0)
                val decay = exp(-t * 5.2)
                val sub = sin(2.0 * PI * (62.0 - t * 18.0) * t) * 0.55
                val tritone = sin(2.0 * PI * 311.1 * t) * 0.25 + sin(2.0 * PI * 440.0 * t + sin(2.0 * PI * 27.0 * t) * 2.5) * 0.28
                val whisperNoise = (rng.nextDouble() * 2.0 - 1.0) * exp(-t * 14.0) * 0.18
                val sample = ((sub + tritone + whisperNoise) * attack * decay * 0.62).coerceIn(-0.72, 0.72)
                pcm[i] = (sample * Short.MAX_VALUE).toInt().toShort()
            }
            playPcmBuffer(pcm, sampleRate)
        }
    }

    private fun playPcmBuffer(pcm: ShortArray, sampleRate: Int) {
        try {
            val track = AudioTrack.Builder()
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
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep((pcm.size * 1000L / sampleRate) + 80L)
            track.stop()
            track.release()
        } catch (_: Throwable) {
            // 静音或无音频设备环境下安全忽略
        }
    }
}
