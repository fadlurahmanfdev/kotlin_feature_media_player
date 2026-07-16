package com.fadlurahmanfdev.medx_player.api

import com.fadlurahmanfdev.medx_player.domain.model.VideoQuality

interface IMedxVideoPlayerListener : IMedXPlayerListener {
    fun onQualityTrackChanged(qualities: List<VideoQuality>)
    fun onQualityChanged(selectedQuality: VideoQuality?)
}