package com.fadlurahmanfdev.medx_player.api

/**
 * Core playback controls that can be used by audio, video, and media-session players.
 */
interface IMedXPlayerController {
    /**
     * Prepares the current queue before playback.
     *
     * @param playWhenReady true to start playing automatically after prepared.
     */
    fun prepare(playWhenReady: Boolean)

    /** Starts or resumes playback. */
    fun play()

    /** Pauses playback and keeps current position. */
    fun pause()

    /**
     * Seeks within the current media item.
     *
     * @param positionMs target position in milliseconds.
     */
    fun seekTo(positionMs: Long)

    /**
     * Seeks to a specific item in queue and position in that item.
     *
     * @param mediaItemIndex target queue index.
     * @param positionMs target position in milliseconds for that item.
     */
    fun seekTo(mediaItemIndex: Int, positionMs: Long)

    /** Moves playback to the next queue item. */
    fun seekToNextMediaItem()

    /** Moves playback to the previous queue item. */
    fun seekToPreviousMediaItem()

    /** Stops playback. */
    fun stop()

    /** Releases player resources. Call when no longer needed. */
    fun release()
}
