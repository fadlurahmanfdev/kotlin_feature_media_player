package com.fadlurahmanfdev.medx_player.api

import com.fadlurahmanfdev.medx_player.domain.model.VideoQuality

interface IMedxVideoPlayerListener : IMedxPlayerListener {
    fun onQualityTrackChanged(qualities: List<VideoQuality>)
    fun onQualityChanged(selectedQuality: VideoQuality?)
}