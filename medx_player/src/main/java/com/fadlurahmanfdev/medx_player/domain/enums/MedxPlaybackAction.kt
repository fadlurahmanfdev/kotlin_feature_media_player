package com.fadlurahmanfdev.medx_player.domain.enums

/**
 * High-level playback action for analytics/logging callbacks.
 */
enum class MedxPlaybackAction {
    /** Queue is being prepared. */
    PREPARE,
    /** Playback starts or resumes. */
    PLAY,
    /** Playback is paused. */
    PAUSE,
    /** Playback is stopped. */
    STOP
}