package com.fadlurahmanfdev.medx_player.internal.player

import androidx.media3.common.C
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.exoplayer.ExoPlayer
import com.fadlurahmanfdev.medx_player.domain.model.VideoQuality
import com.fadlurahmanfdev.medx_player.internal.logger.MedxPlayerLogger

internal class MedXVideoQualityManager {
    private var availableVideoQualities: List<VideoQuality> = emptyList()
    private var selectedVideoQuality: VideoQuality? = null

    fun onTracksChanged(tracks: Tracks): VideoQualitySelection {
        val discoveredQualities = mutableListOf<VideoQuality>()
        tracks.groups.forEach { group ->
            if (group.type != C.TRACK_TYPE_VIDEO) return@forEach
            for (i in 0 until group.length) {
                if (!group.isTrackSupported(i)) continue
                discoveredQualities += VideoQuality(
                    format = group.getTrackFormat(i),
                    trackGroup = group.mediaTrackGroup,
                    index = i
                )
            }
        }

        availableVideoQualities = discoveredQualities.sortedWith(
            compareByDescending<VideoQuality> { it.format.height }
                .thenByDescending { it.format.bitrate }
        )

        selectedVideoQuality = selectedVideoQuality?.let { selected ->
            availableVideoQualities.find { candidate ->
                candidate.index == selected.index && candidate.trackGroup == selected.trackGroup
            }
        }

        return VideoQualitySelection(
            availableQualities = availableVideoQualities,
            selectedQuality = selectedVideoQuality
        ).also {
            MedxPlayerLogger.debug(
                this::class.java.simpleName,
                "onTracksChanged available=${it.availableQualities.size} selected=${it.selectedQuality?.toDisplayLabel() ?: "auto"}"
            )
        }
    }

    fun select(exoPlayer: ExoPlayer, quality: VideoQuality): VideoQuality {
        MedxPlayerLogger.info(
            this::class.java.simpleName,
            "select quality=${quality.toDisplayLabel()}"
        )
        val override = TrackSelectionOverride(quality.trackGroup, listOf(quality.index))
        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
            .buildUpon()
            .setOverrideForType(override)
            .build()
        selectedVideoQuality = quality
        return quality
    }

    fun clearSelection(exoPlayer: ExoPlayer) {
        MedxPlayerLogger.info(this::class.java.simpleName, "clear quality override")
        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
            .buildUpon()
            .clearOverridesOfType(C.TRACK_TYPE_VIDEO)
            .build()
        selectedVideoQuality = null
    }

    fun getAvailableQualities(): List<VideoQuality> = availableVideoQualities

    fun getSelectedQuality(): VideoQuality? = selectedVideoQuality
}

internal data class VideoQualitySelection(
    val availableQualities: List<VideoQuality>,
    val selectedQuality: VideoQuality?,
)
