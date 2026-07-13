package com.fadlurahmanfdev.medx_player.player

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import com.fadlurahmanfdev.medx_player.domain.IMedxPlayer
import com.fadlurahmanfdev.medx_player.internal.media_source.MedxResourceManager

/**
 * Base class for playing an audio from remote, resources, etc.
 * */
abstract class BaseMedxPlayer(private val context: Context) : IMedxPlayer,
    Player.Listener {
    override lateinit var exoPlayer: ExoPlayer


    private val handler = Handler(Looper.getMainLooper())
    private val audioPositionRunnable = object : Runnable {
        override fun run() {
            if (exoPlayer.currentPosition > 0 && position != exoPlayer.currentPosition) {

            }
            handler.postDelayed(this, 500)
        }
    }


    /**
     * Initialize the media player class, usually initialize exo player & media session.
     * */
    override fun initialize() {
        exoPlayer = ExoPlayer.Builder(context).build()
        exoPlayer.addListener(this)
    }

    /**
     * Listening audio position changed every n seconds.
     * */
    open fun listenPosition() {
        handler.postDelayed(audioPositionRunnable, 250)
    }

    /**
     * Remove listener audio position changed every n seconds.
     * */
    private fun removeListenerPosition() {
        handler.removeCallbacks(audioPositionRunnable)
    }

    private fun updatePosition(position: Long) {

    }

    @OptIn(UnstableApi::class)
    override fun setMediaItems(mediaItems: List<MediaItem>) {

    }

    override fun prepare(playWhenReady: Boolean) {
        exoPlayer.playWhenReady = playWhenReady
        exoPlayer.prepare()
        listenPosition()
    }

    /**
     * Play audio that have resource from remote or internet.
     *
     * @param mediaItems list of media item that want to be played.
     *
     * @see [MedxResourceManager.httpDatasourceFactory]
     * */
    override fun play() {
        listenPosition()
    }

    /**
     * pause an audio that currently playing.
     *
     * */
    override fun pause() {
        removeListenerPosition()
        exoPlayer.pause()
    }

    override fun onPlayerError(error: PlaybackException) {
        super.onPlayerError(error)
    }

    override fun onPlayerErrorChanged(error: PlaybackException?) {
        super.onPlayerErrorChanged(error)
    }

    /**
     * stop an audio that currently playing.
     *
     * */
    override fun stop() {
        removeListenerPosition()
        exoPlayer.stop()
        updatePosition(0L)
    }

    /**
     * check if the player has previous media item
     * */
    override fun hasPreviousMediaItem(): Boolean = exoPlayer.hasPreviousMediaItem()

    /**
     * check if the player has next media item
     * */
    override fun hasNextMediaItem(): Boolean = exoPlayer.hasNextMediaItem()

    /**
     * release audio player instance.
     *
     * */
    override fun release() {
        stop()
        exoPlayer.release()
    }

    override fun onPlaybackStateChanged(playbackState: Int) {
    }

    override fun onIsPlayingChanged(isPlaying: Boolean) {
        super.onIsPlayingChanged(isPlaying)
    }

    override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) {
        super.onMediaMetadataChanged(mediaMetadata)
    }
}