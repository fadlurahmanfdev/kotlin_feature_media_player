package com.fadlurahmanfdev.medx_player.internal.constant

import com.fadlurahmanfdev.medx_player.domain.exception.MedxException

object MedxErrorConstant {
    val MEDIA_ITEM_MISSING = MedxException(code = "MEDIA_ITEM_MISSING", message = "Cannot play audio, probably caused by media item is missing or empty")
    val EXOPLAYER_NOT_INITIALIZED = MedxException(code = "EXOPLAYER_NOT_INITIALIZED", message = "ExoPlayer have not initialized")
    val NOTIFICATION_ID_MISSING = MedxException(code = "NOTIFICATION_ID_MISSING", message = "The notification id is missing, notification ID is needed when start foreground service")
}