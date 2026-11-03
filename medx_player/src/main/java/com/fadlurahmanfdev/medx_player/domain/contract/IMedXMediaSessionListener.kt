package com.fadlurahmanfdev.medx_player.domain.contract

/**
 * Listener for playback events when controlling a MediaSession-backed player
 * via [com.fadlurahmanfdev.medx_player.api.MedXMediaSessionServicePlayer].
 *
 * Same callbacks as [IMedXPlayerListener]; use this type to make the media-session
 * integration intent explicit at the call site.
 */
interface IMedXMediaSessionListener : IMedXPlayerListener
