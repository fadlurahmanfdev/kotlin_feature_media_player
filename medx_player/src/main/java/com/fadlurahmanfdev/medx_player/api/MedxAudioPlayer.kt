package com.fadlurahmanfdev.medx_player.api

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.MediaSource
import com.fadlurahmanfdev.medx_player.base.IMedxPlayerListener
import com.fadlurahmanfdev.medx_player.data.enums.MedxPlayerState
import com.fadlurahmanfdev.medx_player.domain.IMedxPlayer
import com.fadlurahmanfdev.medx_player.enums.MedxPlaybackAction

class MedxAudioPlayer(
    val context: Context,
) : IMedxPlayer, Player.Listener {
    override lateinit var exoPlayer: ExoPlayer
    private var _position: Long = 0L
    override val position: Long
        get() = _position
    private var _duration: Long = 0L
    override val duration: Long
        get() = _duration
    override val isPlaying: Boolean
        get() = exoPlayer.isPlaying

    private var listener: IMedxPlayerListener? = null

    private val handler = Handler(Looper.getMainLooper())

    private val audioPositionRunnable = object : Runnable {
        override fun run() {
            _position = exoPlayer.currentPosition
            listener?.onPositionChanged(position)
            handler.postDelayed(this, 500)
        }
    }

    fun addListener(listener: IMedxPlayerListener) {
        this.listener = listener
    }

    override fun initialize() {
        exoPlayer = ExoPlayer.Builder(context).build()
        exoPlayer.addListener(this)
    }

    override fun setMediaItems(mediaItems: List<MediaItem>) = exoPlayer.setMediaItems(mediaItems)

    override fun addMediaItems(mediaItems: List<MediaItem>) = exoPlayer.addMediaItems(mediaItems)

    @UnstableApi
    override fun setMediaSources(mediaSources: List<MediaSource>) = exoPlayer.setMediaSources(mediaSources)

    @UnstableApi
    override fun addMediaSources(mediaSources: List<MediaSource>) = exoPlayer.addMediaSources(mediaSources)

    private fun listenPosition() {
        handler.postDelayed(audioPositionRunnable, 250)
    }

    override fun prepare(playWhenReady: Boolean) {
        exoPlayer.playWhenReady = playWhenReady
        exoPlayer.prepare()

        if (playWhenReady) {
            listenPosition()
        }
    }

    override fun play() {
        if (exoPlayer.playbackState == Player.STATE_READY) {
            exoPlayer.play()
            listenPosition()
        } else if (exoPlayer.playbackState == Player.STATE_IDLE) {
            prepare(playWhenReady = true)
        }
    }

    override fun pause() = exoPlayer.pause()
    override fun stop() {
        listener?.onPlaybackActionChanged(MedxPlaybackAction.STOP)
        exoPlayer.stop()
        seekTo(0)
        handler.removeCallbacks(audioPositionRunnable)
    }

    override fun release() = exoPlayer.release()
    override fun seekTo(positionMs: Long) {
        exoPlayer.seekTo(positionMs)
        _position = positionMs
        listener?.onPositionChanged(positionMs)
    }

    override fun seekTo(mediaItemIndex: Int, positionMs: Long) {
        exoPlayer.seekTo(mediaItemIndex, positionMs)
        _position = positionMs
        listener?.onPositionChanged(positionMs)
    }

    override fun hasNextMediaItem(): Boolean = exoPlayer.hasNextMediaItem()
    override fun seekToNextMediaItem() = exoPlayer.seekToNextMediaItem()

    override fun hasPreviousMediaItem(): Boolean = exoPlayer.hasPreviousMediaItem()
    override fun seekToPreviousMediaItem() = exoPlayer.seekToPreviousMediaItem()

    override fun onPlayerError(error: PlaybackException) {
        super.onPlayerError(error)
        Log.e(this::class.java.simpleName, "[Medx-LOG-%%%]: onPlayerError: $error")
    }

    override fun onPlayerErrorChanged(error: PlaybackException?) {
        super.onPlayerErrorChanged(error)
        Log.e(this::class.java.simpleName, "[Medx-LOG-%%%]: onPlayerErrorChanged: $error")
    }

    override fun onIsPlayingChanged(isPlaying: Boolean) {
        super.onIsPlayingChanged(isPlaying)
        listener?.onIsPlayingChanged(isPlaying)
    }

    override fun onPlaybackStateChanged(playbackState: Int) {
        super.onPlaybackStateChanged(playbackState)
        when (playbackState) {
            Player.STATE_IDLE -> listener?.onPlayerStateChanged(MedxPlayerState.IDLE)
            Player.STATE_BUFFERING -> listener?.onPlayerStateChanged(MedxPlayerState.BUFFERING)
            Player.STATE_READY -> {
                _duration = exoPlayer.duration
                listener?.onDurationChanged(duration)
                listener?.onPlayerStateChanged(MedxPlayerState.READY)
            }

            Player.STATE_ENDED -> listener?.onPlayerStateChanged(MedxPlayerState.ENDED)
        }
    }
}