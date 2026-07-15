package com.fadlurahmanfdev.medx_player.domain.exception

data class MedxException(
    val code: String,
    override val message: String?,
    override val cause: Throwable?
) : Throwable(message = message, cause = cause)
