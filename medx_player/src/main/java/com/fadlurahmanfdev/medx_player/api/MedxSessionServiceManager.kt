package com.fadlurahmanfdev.medx_player.api

import android.content.ComponentName
import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.fadlurahmanfdev.medx_player.MedxPlayer
import com.fadlurahmanfdev.medx_player.base.IMedxPlayerListener
import com.fadlurahmanfdev.medx_player.data.enums.MedxPlayerState
import com.fadlurahmanfdev.medx_player.enums.MedxPlaybackAction
import com.fadlurahmanfdev.medx_player.service.MedxMediaSessionService
import com.fadlurahmanfdev.medx_player.utilities.MedxPlayerLogger
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.Runnable

class MedxSessionServiceManager {
    lateinit var sessionToken: SessionToken
    lateinit var mediaController: MediaController
    private lateinit var mediaPreparationListener: MediaPreparationListener
    private var mediaPlayerListener: IMedxPlayerListener? = null
    private val handler = Handler(Looper.getMainLooper())
    private var _position: Long = 0L
    val position: Long get() = _position

    private var _duration: Long = 0L
    val duration: Long get() = _duration

    var playerState: MedxPlayerState = MedxPlayerState.IDLE
    val isPlaying: Boolean get() = mediaController.isPlaying

    fun <T : MedxMediaSessionService> initialize(
        context: Context,
        mediaPreparationListener: MediaPreparationListener,
        mediaPlayerListener: IMedxPlayerListener? = null,
        clazz: Class<T>,
    ) {
        this.mediaPreparationListener = mediaPreparationListener
        this.mediaPlayerListener = mediaPlayerListener
        sessionToken = SessionToken(context, ComponentName(context, clazz))
        val mediaControllerFuture = MediaController.Builder(context, sessionToken).buildAsync()

        mediaControllerFuture.addListener({
            mediaController = mediaControllerFuture.get()
            listeningMediaPosition()
            initMediaListener()
            mediaPreparationListener.onReady()
        }, MoreExecutors.directExecutor())
    }

    private val positionRunnable = object : Runnable {
        override fun run() {
            updatePosition(mediaController.currentPosition)
            handler.postDelayed(this, 250)
        }
    }

    private fun updatePosition(position: Long) {
        _position = position
        mediaPlayerListener?.onPositionChanged(position)
    }

    private fun listeningMediaPosition() {
        handler.postDelayed(positionRunnable, 250)
    }

    private fun initMediaListener() {
        mediaController.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                super.onPlaybackStateChanged(playbackState)
                when (playbackState) {
                    Player.STATE_IDLE -> {
                        changePlayerState(MedxPlayerState.IDLE)
                    }

                    Player.STATE_BUFFERING -> {
                        changePlayerState(MedxPlayerState.BUFFERING)
                    }

                    Player.STATE_READY -> {
                        _duration = mediaController.duration
                        mediaPlayerListener?.onDurationChanged(duration)
                        changePlayerState(MedxPlayerState.READY)
                    }

                    Player.STATE_ENDED -> {
                        changePlayerState(MedxPlayerState.ENDED)
                    }
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                super.onIsPlayingChanged(isPlaying)
                mediaPlayerListener?.onIsPlayingChanged(isPlaying)
            }
        })
    }

    fun setMediaItems(items: List<MediaItem>) = mediaController.setMediaItems(items)
    fun prepare(playWhenReady: Boolean = true) {
        mediaController.playWhenReady = playWhenReady
        mediaController.prepare()
    }

    fun play() = mediaController.play()
    fun pause() = mediaController.pause()
    fun stop() {
        mediaPlayerListener?.onPlaybackActionChanged(MedxPlaybackAction.STOP)
        mediaController.stop()
        handler.removeCallbacks(positionRunnable)
        mediaController.seekTo(0L)
        updatePosition(0L)
        mediaPlayerListener?.onIsPlayingChanged(false)
    }

    fun hasPreviousMediaItem(): Boolean = mediaController.hasPreviousMediaItem()

    fun seekToPreviousMediaItem() = mediaController.seekToPreviousMediaItem()

    fun hasNextMediaItem(): Boolean = mediaController.hasNextMediaItem()

    fun seekToNextMediaItem() = mediaController.seekToNextMediaItem()
    fun seekTo(mediaItemIndex: Int, positionMs: Long) =
        mediaController.seekTo(mediaItemIndex, positionMs)

    fun seekTo(positionMs: Long) = mediaController.seekTo(positionMs)

    private fun changePlayerState(state: MedxPlayerState) {
        playerState = state
        mediaPlayerListener?.onPlayerStateChanged(state)
    }

    interface MediaPreparationListener {
        fun onReady()
    }
}