package com.fadlurahmanfdev.medx_player.domain.contract

/**
 * Full player surface: playback controls, queue, and navigation.
 *
 * Implemented by [com.fadlurahmanfdev.medx_player.api.MedXAudioPlayer],
 * [com.fadlurahmanfdev.medx_player.api.MedXVideoPlayer], and
 * [com.fadlurahmanfdev.medx_player.api.MedXMediaSessionServicePlayer].
 */
interface IMedXPlayer : IMedXPlayerController, IMedXQueueController, IMedXNavigator {
    /**
     * Current playback position of the active media item, in milliseconds.
     *
     * Possible values: `0` .. [duration] while media is loaded; `0` when idle/empty.
     */
    val position: Long

    /**
     * Duration of the current media item, in milliseconds.
     *
     * Possible values: `> 0` when known; `0` or [androidx.media3.common.C.TIME_UNSET]-mapped
     * equivalent when unknown (e.g. live / not yet prepared).
     */
    val duration: Long

    /**
     * Whether media is currently playing (not paused/stopped/idle).
     *
     * Possible values: `true` while audio/video is advancing; `false` otherwise.
     */
    val isPlaying: Boolean
}
