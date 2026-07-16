package com.fadlurahmanfdev.medx_player.api

/**
 * Navigation capability for queue-based playback.
 */
interface IMedXNavigator {
    /**
     * @return true when there is an item after the current item.
     */
    fun hasNextMediaItem(): Boolean

    /**
     * @return true when there is an item before the current item.
     */
    fun hasPreviousMediaItem(): Boolean
}
