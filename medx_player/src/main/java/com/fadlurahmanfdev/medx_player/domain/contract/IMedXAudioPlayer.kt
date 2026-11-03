package com.fadlurahmanfdev.medx_player.domain.contract

/**
 * Contract for in-process audio playback (no foreground service required).
 *
 * Use [com.fadlurahmanfdev.medx_player.api.MedXAudioPlayer] as the default implementation.
 * Call [initialize] once before setting media or controlling playback.
 */
interface IMedXAudioPlayer : IMedXPlayer {
    /**
     * Initializes the underlying ExoPlayer engine and registers [listener].
     *
     * Must be called once before [IMedXQueueController.setMediaItems] / [IMedXPlayerController.prepare].
     *
     * @param listener receives playback events (state, position, queue, play/pause).
     * Possible fill: implement [IMedXPlayerListener] on your Activity/Fragment, or pass
     * `object : IMedXPlayerListener { ... }` and override only the callbacks you need
     * (all methods have empty default implementations).
     */
    fun initialize(listener: IMedXPlayerListener)
}
