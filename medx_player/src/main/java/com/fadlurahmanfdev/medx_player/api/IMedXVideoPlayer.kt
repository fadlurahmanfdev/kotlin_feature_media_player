package com.fadlurahmanfdev.medx_player.api

import android.content.Context
import androidx.media3.exoplayer.ExoPlayer
import com.fadlurahmanfdev.medx_player.domain.model.VideoQuality

interface IMedXVideoPlayer : IMedXPlayer {
    val exoPlayer: ExoPlayer
    fun initialize(listener: IMedxVideoPlayerListener)
    fun getAvailableVideoQualities(): List<VideoQuality>
    fun getSelectedVideoQuality(): VideoQuality?
    fun selectVideoQuality(quality: VideoQuality)
    fun clearVideoQualityOverride()
}