package com.fadlurahmanfdev.medx_player.api

import android.content.Context
import androidx.media3.common.C
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import com.fadlurahmanfdev.medx_player.internal.player.MedxPlayerEngine
import com.fadlurahmanfdev.medx_player.domain.model.VideoQuality

class MedxVideoPlayer(
    override val context: Context,
) : MedxPlayerEngine<IMedxVideoPlayerListener>(context) {

    private var trackQualities = arrayListOf<VideoQuality>()
    private var selectedQualityOverride: VideoQuality? = null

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

        listener?.onQualityTrackChanged(trackQualities)
        listener?.onQualityChanged(selectedQualityOverride)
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
        listener?.onQualityChanged(selectedQualityOverride)
    }

    fun clearVideoQualityOverride() {
        exoPlayer.trackSelectionParameters =
            exoPlayer.trackSelectionParameters
                .buildUpon()
                .clearOverridesOfType(C.TRACK_TYPE_VIDEO)
                .build()
        selectedQualityOverride = null
        listener?.onQualityChanged(null)
    }

    private fun isSameQuality(first: VideoQuality, second: VideoQuality): Boolean {
        return first.index == second.index && first.trackGroup == second.trackGroup
    }
}