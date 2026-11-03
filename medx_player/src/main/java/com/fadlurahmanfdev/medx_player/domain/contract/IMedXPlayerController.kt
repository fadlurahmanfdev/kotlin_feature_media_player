package com.fadlurahmanfdev.medx_player.domain.contract

/**
 * Core playback controls shared by all MedX players.
 *
 * Typical order: set/add media → [prepare] → [play] / [pause] → [release] when done.
 */
interface IMedXPlayerController {
    /**
     * Prepares the current media queue for playback.
     *
     * @param playWhenReady whether playback should start automatically after prepare.
     * Possible values:
     * - `true` — start playing as soon as the player is ready
     * - `false` — prepare only; call [play] later to start
     */
    fun prepare(playWhenReady: Boolean)

    /**
     * Starts or resumes playback of the current media item.
     */
    fun play()

    /**
     * Pauses playback while keeping the current position and queue.
     */
    fun pause()

    /**
     * Seeks within the current media item.
     *
     * @param positionMs target position in milliseconds from the start of the item.
     * Possible values: `0` .. [IMedXPlayer.duration] (values outside the range are clamped by the player).
     */
    fun seekTo(positionMs: Long)

    /**
     * Seeks to a specific media item in the queue and a position within that item.
     *
     * @param mediaItemIndex zero-based index in the current queue.
     * Possible values: `0` .. `queueSize - 1`.
     * @param positionMs target position in milliseconds within that media item.
     * Possible values: `0` .. item duration (clamped by the player).
     */
    fun seekTo(mediaItemIndex: Int, positionMs: Long)

    /**
     * Moves to the next media item in the queue, if one exists.
     *
     * Prefer checking [IMedXNavigator.hasNextMediaItem] before calling when you need to update UI.
     */
    fun seekToNextMediaItem()

    /**
     * Moves to the previous media item in the queue, if one exists.
     *
     * Prefer checking [IMedXNavigator.hasPreviousMediaItem] before calling when you need to update UI.
     */
    fun seekToPreviousMediaItem()

    /**
     * Stops playback and resets the player to an idle-like state without releasing resources.
     *
     * Use [release] when you no longer need the player instance.
     */
    fun stop()

    /**
     * Releases player resources. After this call the player must not be used again;
     * create a new instance instead.
     */
    fun release()
}
