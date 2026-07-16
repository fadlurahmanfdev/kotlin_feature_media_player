package com.fadlurahmanfdev.medx_player.api

/**
 * Player API for controlling playback through [androidx.media3.session.MediaController].
 */
interface IMedXMediaSessionServicePlayer : IMedXPlayer {
    /**
     * True when [androidx.media3.session.MediaController] is connected to service session.
     */
    val isConnected: Boolean

    /**
     * Initializes internal engine and starts sending callbacks from media session controller.
     *
     * @param listener callback receiver for playback events.
     */
    fun initialize(listener: IMedXMediaSessionListener)
}