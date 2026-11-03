package com.fadlurahmanfdev.medx_player.domain.enums

/**
 * High-level playback action for analytics/logging callbacks via
 * [com.fadlurahmanfdev.medx_player.domain.contract.IMedXPlayerListener.onPlaybackActionChanged].
 *
 * Possible values: [PREPARE], [PLAY], [PAUSE], [STOP].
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
