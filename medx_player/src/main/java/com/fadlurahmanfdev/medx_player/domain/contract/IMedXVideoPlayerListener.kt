package com.fadlurahmanfdev.medx_player.domain.contract

import com.fadlurahmanfdev.medx_player.domain.model.VideoQuality

interface IMedXVideoPlayerListener : IMedXPlayerListener {
    fun onQualityTrackChanged(qualities: List<VideoQuality>)
    fun onQualityChanged(selectedQuality: VideoQuality?)
}
