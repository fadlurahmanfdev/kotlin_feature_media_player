package com.fadlurahmanfdev.medx_player.api

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.MediaSource
import com.fadlurahmanfdev.medx_player.internal.media_source.MedxResourceManager
import com.fadlurahmanfdev.medx_player.internal.media_source.IMedxResourceManager
import com.fadlurahmanfdev.medx_player.core.MedxPlayerStateMapper
import com.fadlurahmanfdev.medx_player.internal.player.MedxPlayerEngine
import com.fadlurahmanfdev.medx_player.model.VideoQuality

class MedxVideoPlayer(
    override val context: Context,
) : MedxPlayerEngine(context) {

    private var trackQualities = arrayListOf<VideoQuality>()
    private var selectedQualityOverride: VideoQuality? = null

    private var videoListener: Listener? = null

    fun setVideoListener(listener: Listener) {
        this.videoListener = listener
    }

    override fun onTracksChanged(tracks: Tracks) {
        super.onTracksChanged(tracks)

        val discoveredQualities = arrayListOf<VideoQuality>()
        tracks.groups.forEach { group ->
            if (group.type == C.TRACK_TYPE_VIDEO) {
                for (i in 0 until group.length) {
                    if (!group.isTrackSupported(i)) continue

                    val format = group.getTrackFormat(i)
                    discoveredQualities.add(
                        VideoQuality(format = format, trackGroup = group.mediaTrackGroup, index = i)
                    )
                }
            } else if (group.type == C.TRACK_TYPE_TEXT) {
                for (i in 0 until group.length) {
                    if (!group.isTrackSupported(i)) continue

                    val format = group.getTrackFormat(i)
                    println("masuk language: ${format.language}")
                    println("masuk label: ${format.label}")
                    println("masuk sampleMimeType: ${format.sampleMimeType}")
                    println("masuk isTrackSelected: ${group.isTrackSelected(i)}")
                    println("masuk isTrackSupported: ${group.isTrackSupported(i)}")
                }
            }
        }

        trackQualities = ArrayList(
            discoveredQualities.sortedWith(
                compareByDescending<VideoQuality> { it.format.height }
                    .thenByDescending { it.format.bitrate }
            )
        )

        selectedQualityOverride = selectedQualityOverride?.let { selected ->
            trackQualities.find { isSameQuality(it, selected) }
        }

        videoListener?.onQualityTrackChanged(trackQualities)
        videoListener?.onQualityChanged(selectedQualityOverride)
    }

    fun getAvailableVideoQualities(): List<VideoQuality> = trackQualities.toList()

    fun getSelectedVideoQuality(): VideoQuality? = selectedQualityOverride

    fun selectVideoQuality(quality: VideoQuality) {
        val override = TrackSelectionOverride(
            quality.trackGroup,
            listOf(quality.index)
        )
        exoPlayer.trackSelectionParameters =
            exoPlayer.trackSelectionParameters
                .buildUpon()
                .setOverrideForType(override)
                .build()
        selectedQualityOverride = quality
        videoListener?.onQualityChanged(selectedQualityOverride)
    }

    fun clearVideoQualityOverride() {
        exoPlayer.trackSelectionParameters =
            exoPlayer.trackSelectionParameters
                .buildUpon()
                .clearOverridesOfType(C.TRACK_TYPE_VIDEO)
                .build()
        selectedQualityOverride = null
        videoListener?.onQualityChanged(null)
    }

    private fun isSameQuality(first: VideoQuality, second: VideoQuality): Boolean {
        return first.index == second.index && first.trackGroup == second.trackGroup
    }

    interface Listener : IMedxPlayerListener {
        fun onQualityTrackChanged(qualities: List<VideoQuality>)
        fun onQualityChanged(selectedQuality: VideoQuality?)
    }
}