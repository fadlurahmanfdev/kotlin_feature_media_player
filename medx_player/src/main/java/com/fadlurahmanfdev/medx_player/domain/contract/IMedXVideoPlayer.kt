package com.fadlurahmanfdev.medx_player.domain.contract

import com.fadlurahmanfdev.medx_player.domain.model.VideoQuality

interface IMedXVideoPlayer : IMedXPlayer, IMedXVideoQueueController {
    fun initialize(listener: IMedXVideoPlayerListener)
    fun getAvailableVideoQualities(): List<VideoQuality>
    fun getSelectedVideoQuality(): VideoQuality?
    fun selectVideoQuality(quality: VideoQuality)
    fun clearVideoQualityOverride()
}
