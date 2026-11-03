package com.fadlurahmanfdev.medx_player.domain.model

import androidx.media3.common.Format
import androidx.media3.common.TrackGroup

/**
 * A selectable video quality option discovered from active track groups
 * (typically HLS / adaptive streams).
 *
 * Use [toDisplayLabel] for UI (e.g. spinner / dialog), and pass the same instance
 * back to [com.fadlurahmanfdev.medx_player.domain.contract.IMedXVideoPlayer.selectVideoQuality].
 *
 * @param format media format metadata for this quality option
 * (height, bitrate, codecs, etc. from Media3).
 * @param trackGroup track group that owns this quality.
 * @param index index of the selected format inside [trackGroup]
 * (possible values: `0` .. `trackGroup.length - 1`).
 */
data class VideoQuality(
    val format: Format,
    val trackGroup: TrackGroup,
    val index: Int,
) {
    /**
     * Converts current quality into a short label for UI.
     *
     * @return label like `"720p"` / `"1080p"` when [Format.height] is available,
     * or `"Unknown"` when height is unavailable (`<= 0`).
     */
    fun toDisplayLabel(): String {
        val heightLabel = if (format.height > 0) "${format.height}p" else "Unknown"
        return heightLabel
    }
}
