package com.fadlurahmanfdev.medx_player.domain.contract

/**
 * Player contract for playback controlled through a MediaSession [androidx.media3.session.MediaController].
 *
 * Typical use: foreground service hosts ExoPlayer; the UI connects with a controller and
 * drives playback via this API.
 */
interface IMedXMediaSessionServicePlayer : IMedXPlayer {
    /** Whether the underlying [androidx.media3.session.MediaController] is connected to the session. */
    val isConnected: Boolean

    /**
     * Initializes the player engine and registers [listener].
     *
     * @param listener receives playback events from the media session controller.
     * Possible fill: `object : IMedXMediaSessionListener { ... }` or a class implementing it
     * (all [IMedXPlayerListener] callbacks are optional defaults).
     */
    fun initialize(listener: IMedXMediaSessionListener)

    /**
     * Returns `true` when the session controller already has one or more media items loaded.
     *
     * Use this when re-entering the UI to decide whether to start a new queue or continue
     * the existing session playback.
     */
    fun hasMediaItems(): Boolean

    /**
     * Pushes the current media item, queue, duration, position, and play state to the listener,
     * and resumes position updates when playback is active.
     *
     * Call this after [initialize] when reconnecting to a session that is already playing
     * or paused with media loaded. Media3 does not re-fire transition events for existing state.
     */
    fun syncPlaybackState()
}
