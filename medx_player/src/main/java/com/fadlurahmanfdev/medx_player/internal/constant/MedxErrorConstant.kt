package com.fadlurahmanfdev.medx_player.internal.constant

import com.fadlurahmanfdev.medx_player.domain.exception.MedxException

object MedxErrorConstant {
    val EXOPLAYER_NOT_INITIALIZED = MedxException(
        code = "EXOPLAYER_NOT_INITIALIZED",
        message = "ExoPlayer have not initialized",
        cause = null
    )
    val MEDIA_CONTROLLER_NOT_INITIALIZED = MedxException(
        code = "MEDIA_CONTROLLER_NOT_INITIALIZED",
        message = "MediaController have not initialized",
        cause = null
    )
}