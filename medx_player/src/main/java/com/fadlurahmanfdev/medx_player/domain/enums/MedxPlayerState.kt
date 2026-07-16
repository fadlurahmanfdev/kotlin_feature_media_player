package com.fadlurahmanfdev.medx_player.domain.enums

/**
 * Playback state representation used by MedX listeners.
 */
enum class MedxPlayerState {
    /** Player is idle and has not prepared playback yet. */
    IDLE,
    /** Player is preparing or buffering data. */
    BUFFERING,
    /** Player is ready to play or already playing. */
    READY,
    /** Playback reached end of current item/queue. */
    ENDED
}