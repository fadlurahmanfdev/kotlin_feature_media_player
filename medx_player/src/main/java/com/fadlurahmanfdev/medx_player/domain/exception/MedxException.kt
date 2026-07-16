package com.fadlurahmanfdev.medx_player.domain.exception

/**
 * Base exception model used by MedX library.
 *
 * @param code stable error code for programmatic handling.
 * @param message readable error message.
 * @param cause original throwable cause, if available.
 */
data class MedxException(
    val code: String,
    override val message: String?,
    override val cause: Throwable?
) : Throwable(message = message, cause = cause)
