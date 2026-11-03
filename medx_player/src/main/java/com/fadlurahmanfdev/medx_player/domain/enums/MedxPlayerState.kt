package com.fadlurahmanfdev.medx_player.domain.enums

/**
 * Playback state representation delivered via
 * [com.fadlurahmanfdev.medx_player.domain.contract.IMedXPlayerListener.onPlayerStateChanged].
 *
 * Possible values: [IDLE], [BUFFERING], [READY], [ENDED].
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
