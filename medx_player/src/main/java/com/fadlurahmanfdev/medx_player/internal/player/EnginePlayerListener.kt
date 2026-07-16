package com.fadlurahmanfdev.medx_player.internal.player

import androidx.media3.common.MediaMetadata
import androidx.media3.common.Tracks
import com.fadlurahmanfdev.medx_player.domain.enums.MedxPlaybackAction
import com.fadlurahmanfdev.medx_player.domain.enums.MedxPlayerState

internal interface EnginePlayerListener {
    fun onPlayerStateChanged(state: MedxPlayerState) {}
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
     * Triggered when the media meta data of a media item changed.
     *
     * @param mediaMetadata the content of meta data of a media item
     * */
    fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) {}

    /**
     * Triggered when the is playing changed.
     *
     * @param isPlaying whether the media is playing.
     * */
    fun onIsPlayingChanged(isPlaying: Boolean) {}
    fun onTracksChanged(tracks: Tracks) {}
}