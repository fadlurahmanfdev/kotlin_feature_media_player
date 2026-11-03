package com.fadlurahmanfdev.medx_player.domain.exception

/**
 * Base exception model used by the MedX library for programmatic error handling.
 *
 * @param code stable error code for matching in consumer code
 * (possible values depend on the throwing site; treat as an opaque stable string).
 * @param message human-readable error message, or `null` when unavailable.
 * @param cause original throwable cause, or `null` when not chained.
 */
data class MedxException(
    val code: String,
    override val message: String?,
    override val cause: Throwable?
) : Throwable(message = message, cause = cause)
