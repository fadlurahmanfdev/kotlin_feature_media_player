package com.fadlurahmanfdev.medx_player.domain.model

import androidx.media3.common.Format
import androidx.media3.common.TrackGroup

/**
 * A selectable video quality option discovered from active track groups.
 *
 * @param format media format metadata for this quality option.
 * @param trackGroup track group that owns this quality.
 * @param index index of selected format inside [trackGroup].
 */
data class VideoQuality(
    val format: Format,
    val trackGroup: TrackGroup,
    val index: Int,
) {
    /**
     * Converts current quality into a short label for UI.
     *
     * @return label like "720p" or "Unknown" when height is unavailable.
     */
    fun toDisplayLabel(): String {
        val heightLabel = if (format.height > 0) "${format.height}p" else "Unknown"
        return heightLabel
    }
}
