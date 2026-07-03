package com.gad57.awakened.utils

import android.content.Context
import android.media.MediaPlayer
import com.gad57.awakened.R

/**
 * Управляет фоновой музыкой в игре.
 * Поддерживает переключение треков, громкость и паузу.
 */
class SoundManager(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null
    private var currentTrackResId: Int = 0
    private var volume: Float = 0.3f  // 30% громкости по умолчанию

    /**
     * Воспроизвести трек.
     * @param resId — ID ресурса (например, R.raw.menu_theme)
     * @param loop — зацикливать ли трек
     * @param volumeOverride — индивидуальная громкость для этого трека (если null — используется общая)
     */
    fun playTrack(resId: Int, loop: Boolean = true, volumeOverride: Float? = null) {
        // Если этот трек уже играет — ничего не делаем
        if (currentTrackResId == resId && mediaPlayer?.isPlaying == true) {
            return
        }

        // Останавливаем текущий трек
        stop()

        // Создаём новый MediaPlayer
        mediaPlayer = MediaPlayer.create(context, resId).apply {
            isLooping = loop
            val vol = volumeOverride ?: volume
            setVolume(vol, vol)
            start()
        }
        currentTrackResId = resId
    }

    /**
     * Установить общую громкость (0.0 — 1.0).
     */
    fun setVolume(volume: Float) {
        this.volume = volume.coerceIn(0.0f, 1.0f)
        mediaPlayer?.setVolume(this.volume, this.volume)
    }

    /**
     * Остановить музыку и освободить ресурсы.
     */
    fun stop() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        currentTrackResId = 0
    }

    /**
     * Поставить на паузу.
     */
    fun pause() {
        mediaPlayer?.pause()
    }

    /**
     * Возобновить проигрывание.
     */
    fun resume() {
        mediaPlayer?.start()
    }

    /**
     * Проверить, играет ли музыка.
     */
    fun isPlaying(): Boolean {
        return mediaPlayer?.isPlaying == true
    }

    /**
     * Получить ID текущего трека (0 — если ничего не играет).
     */
    fun getCurrentTrackId(): Int = currentTrackResId
}