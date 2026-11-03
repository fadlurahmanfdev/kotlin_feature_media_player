package com.fadlurahmanfdev.medx_player.domain.contract

/**
 * Queue navigation helpers used to enable/disable previous/next UI.
 */
interface IMedXNavigator {
    /**
     * Returns whether there is a next media item after the current one.
     *
     * @return `true` if [IMedXPlayerController.seekToNextMediaItem] can move forward;
     * `false` when at the last item or the queue is empty.
     */
    fun hasNextMediaItem(): Boolean

    /**
     * Returns whether there is a previous media item before the current one.
     *
     * @return `true` if [IMedXPlayerController.seekToPreviousMediaItem] can move backward;
     * `false` when at the first item or the queue is empty.
     */
    fun hasPreviousMediaItem(): Boolean
}
