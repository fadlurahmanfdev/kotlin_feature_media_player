package com.fadlurahmanfdev.medx_player.internal.player

import androidx.media3.common.MediaItem
import androidx.media3.common.Player

internal object QueueSnapshotFactory {
    fun fromPlayer(player: Player): ArrayList<MediaItem> {
        val results = arrayListOf<MediaItem>()
        for (index in 0 until player.mediaItemCount) {
            results.add(player.getMediaItemAt(index))
        }
        return results
    }
}