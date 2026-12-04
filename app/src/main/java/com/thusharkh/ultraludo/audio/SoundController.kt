package com.thusharkh.ultraludo.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.thusharkh.ultraludo.R

/**
 * Sound effects audio controller using Android SoundPool for low-latency playback
 */
class SoundController(private val context: Context) {

    private val soundPool: SoundPool
    private val soundMap = mutableMapOf<SoundEffect, Int>()
    private var isLoaded = false
    var soundEnabled: Boolean = true

    enum class SoundEffect {
        BUTTON_CLICK,
        TOKEN_HOP,
        DICE_ROLL,
        TOKEN_CAPTURE,
        WIN_FANFARE
    }

    init {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(6)
            .setAudioAttributes(audioAttributes)
            .build()

        soundPool.setOnLoadCompleteListener { _, _, status ->
            if (status == 0) {
                isLoaded = true
            }
        }

        loadSounds()
    }

    private fun loadSounds() {
        soundMap[SoundEffect.BUTTON_CLICK] = soundPool.load(context, R.raw.sfx_button_click, 1)
        soundMap[SoundEffect.TOKEN_HOP] = soundPool.load(context, R.raw.sfx_token_hop, 1)
        soundMap[SoundEffect.DICE_ROLL] = soundPool.load(context, R.raw.sfx_dice_roll, 1)
        soundMap[SoundEffect.TOKEN_CAPTURE] = soundPool.load(context, R.raw.sfx_token_capture, 1)
        soundMap[SoundEffect.WIN_FANFARE] = soundPool.load(context, R.raw.sfx_win_fanfare, 1)
    }

    fun play(effect: SoundEffect, volume: Float = 1.0f) {
        if (!soundEnabled) return

        val soundId = soundMap[effect] ?: return
        soundPool.play(soundId, volume, volume, 1, 0, 1.0f)
    }

    fun release() {
        soundPool.release()
    }
}
