package com.fadlurahmanfdev.medx_player.api

import android.content.ComponentName
import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.fadlurahmanfdev.medx_player.internal.mapper.MedxPlayerStateMapper
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.Runnable

class MedXMediaSessionServicePlayer(
    private val context: Context,
) : IMedxPlayer {
    override val position: Long
        get() = mediaController.currentPosition
    override val duration: Long
        get() = mediaController.duration
    override val isPlaying: Boolean
        get() = mediaController.isPlaying

    private var listener: IMedxMediaSessionListener? = null

    private lateinit var sessionToken: SessionToken
    private lateinit var mediaController: MediaController

    private val positionRunnable = object : Runnable {
        override fun run() {
            listener?.onPositionChanged(position)
            handler.postDelayed(this, 250)
        }
    }
    private val handler = Handler(Looper.getMainLooper())
    private fun startListenPosition() {
        stopListenPosition()
        handler.postDelayed(positionRunnable, 250)
    }

    private fun stopListenPosition() {
        handler.removeCallbacks(positionRunnable)
    }

    private fun startListenPlayer() {
        mediaController.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                super.onPlaybackStateChanged(playbackState)
                if (playbackState == Player.STATE_READY) {
                    listener?.onDurationChanged(duration)
                }
                listener?.onPlayerStateChanged(MedxPlayerStateMapper.fromPlaybackState(playbackState))
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                super.onIsPlayingChanged(isPlaying)
                listener?.onIsPlayingChanged(isPlaying)
            }
        })
    }

    fun <T : MedxMediaSessionService> initialize(
        listener: IMedxMediaSessionListener,
        clazz: Class<T>,
    ) {
        this.listener = listener
        sessionToken = SessionToken(context, ComponentName(context, clazz))
        val mediaControllerFuture = MediaController.Builder(context, sessionToken).buildAsync()

        mediaControllerFuture.addListener({
            mediaController = mediaControllerFuture.get()
            startListenPlayer()
            listener.onReady()
        }, MoreExecutors.directExecutor())
    }

    @UnstableApi
    override fun setMediaSources(mediaSources: List<MediaSource>) =
        mediaController.setMediaItems(mediaSources.map { mediaSource -> mediaSource.mediaItem })

    @UnstableApi
    override fun addMediaSources(mediaSources: List<MediaSource>) =
        mediaController.addMediaItems(mediaSources.map { mediaSource -> mediaSource.mediaItem })

    override fun setMediaItems(mediaItems: List<MediaItem>) =
        mediaController.setMediaItems(mediaItems)

    override fun addMediaItems(mediaItems: List<MediaItem>) =
        mediaController.addMediaItems(mediaItems)

    override fun prepare(playWhenReady: Boolean) {
        mediaController.playWhenReady = playWhenReady
        mediaController.prepare()

        if (playWhenReady) {
            startListenPosition()
        }
    }

    override fun play() {
        mediaController.play()
        startListenPosition()
    }

    override fun pause() {
        mediaController.pause()
        stopListenPosition()
    }

    override fun stop() {
        mediaController.stop()
        stopListenPosition()
        listener?.onIsPlayingChanged(false)
        seekTo(0)
    }

    override fun seekTo(positionMs: Long) {
        listener?.onPositionChanged(positionMs)
        mediaController.seekTo(positionMs)
    }

    override fun seekTo(mediaItemIndex: Int, positionMs: Long) {
        listener?.onPositionChanged(positionMs)
        mediaController.seekTo(mediaItemIndex, positionMs)
    }

    override fun hasNextMediaItem(): Boolean = mediaController.hasNextMediaItem()

    override fun seekToNextMediaItem() = mediaController.seekToNextMediaItem()

    override fun hasPreviousMediaItem(): Boolean = mediaController.hasPreviousMediaItem()

    override fun seekToPreviousMediaItem() = mediaController.seekToPreviousMediaItem()

    override fun release() {
        stop()
        mediaController.release()
    }
}