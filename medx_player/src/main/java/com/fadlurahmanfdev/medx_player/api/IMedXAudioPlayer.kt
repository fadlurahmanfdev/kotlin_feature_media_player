package com.fadlurahmanfdev.medx_player.api

/**
 * Audio player API for [MediaItem]-based audio playback.
 */
interface IMedXAudioPlayer : IMedXPlayer {
    /**
     * Initializes internal engine and starts sending player callbacks.
     *
     * @param listener callback receiver for playback events.
     */
    fun initialize(listener: IMedXPlayerListener)
}