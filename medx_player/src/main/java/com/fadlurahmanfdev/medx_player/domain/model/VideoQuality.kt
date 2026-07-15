package com.fadlurahmanfdev.medx_player.domain.model

import androidx.media3.common.Format
import androidx.media3.common.TrackGroup

data class VideoQuality(
    val format: Format,
    val trackGroup: TrackGroup,
    val index: Int,
) {
    fun toDisplayLabel(): String {
        val heightLabel = if (format.height > 0) "${format.height}p" else "Unknown"
        return heightLabel
    }
}
