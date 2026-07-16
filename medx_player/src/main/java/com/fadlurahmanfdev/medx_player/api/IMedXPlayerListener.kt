package com.fadlurahmanfdev.medx_player.api

import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import com.fadlurahmanfdev.medx_player.domain.enums.MedxPlayerState
import com.fadlurahmanfdev.medx_player.domain.enums.MedxPlaybackAction

interface IMedXPlayerListener {
    /**
     * this function triggered when state of audio player changed.
     *
     * @param state the state of the playback (e.g., [MedxPlayerState.IDLE], [MedxPlayerState.BUFFERING], etc)
     * */
    fun onPlayerStateChanged(state: MedxPlayerState) {}
    fun onPlaybackActionChanged(action: MedxPlaybackAction) {}
    /**
     * Triggered when the duration of a media item is available or changed.
     *
     * @param duration the duration of a media item
     * */
    fun onDurationChanged(duration: Long) {}
    /**
     * Triggered when the position of a media item is available or changed.
     *
     * @param position the position of media item
     * */
    fun onPositionChanged(position: Long) {}
    /**
     * Triggered when active item in queue changed.
     *
     * @param mediaItem the current active media item
     * @param mediaItemIndex index of current media item in queue
     * @param uniqueIdentifier unique identifier for active media item
     * */
    fun onCurrentMediaItemChanged(
        mediaItem: MediaItem?,
        mediaItemIndex: Int,
        uniqueIdentifier: String,
    ) {}
    /**
     * Triggered when queue content or index changed.
     *
     * @param mediaItems current queue snapshot
     * @param currentMediaItemIndex index of current active media item
     * */
    fun onQueueChanged(
        mediaItems: List<MediaItem>,
        currentMediaItemIndex: Int,
    ) {
    }

    /**
     * Triggered when the is playing changed.
     *
     * @param isPlaying whether the media is playing.
     * */
    fun onIsPlayingChanged(isPlaying: Boolean) {}
}