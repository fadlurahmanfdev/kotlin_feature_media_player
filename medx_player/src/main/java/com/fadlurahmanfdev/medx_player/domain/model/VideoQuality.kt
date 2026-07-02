package com.fadlurahmanfdev.medx_player.domain.model

import androidx.media3.common.Format
import androidx.media3.common.TrackGroup

data class VideoQuality(
    val format: Format,
    val trackGroup: TrackGroup,
    val index: Int,
)
