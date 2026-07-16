package com.fadlurahmanfdev.medx_player.api

/**
 * Base player contract used by all MedX player implementations.
 */
interface IMedXPlayer : IMedXPlayerController, IMedXQueueController, IMedXNavigator {
    /**
     * Current playback position in milliseconds.
     */
    val position: Long

    /**
     * Duration of current media item in milliseconds.
     */
    val duration: Long

    /**
     * Current play state.
     *
     * true means actively playing, false means paused/stopped/buffering.
     */
    val isPlaying: Boolean
}