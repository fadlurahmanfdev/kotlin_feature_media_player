package com.fadlurahmanfdev.medx_player.api

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.util.Util
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.dash.DashMediaSource
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.rtsp.RtspMediaSource
import androidx.media3.exoplayer.smoothstreaming.SsMediaSource
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import com.fadlurahmanfdev.medx_player.MedxResourceManager
import com.fadlurahmanfdev.medx_player.base.IMedxPlayerListener
import com.fadlurahmanfdev.medx_player.base.IMedxResourceManager
import com.fadlurahmanfdev.medx_player.data.enums.MedxPlayerState
import com.fadlurahmanfdev.medx_player.domain.IMedxPlayer
import com.fadlurahmanfdev.medx_player.enums.MedxPlaybackAction

class MedxAudioPlayer(
    val context: Context,
    private val medxResourceManager: IMedxResourceManager = MedxResourceManager()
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

    @UnstableApi
    fun setMediaItems(mediaItems: List<MediaItem>) {
        val mediaSources: List<MediaSource> = mediaItems.map { mediaItem ->
            val type = inferContentType(mediaItem)
            val httpFactory = medxResourceManager.httpDatasourceFactory()
            val cacheFactory = medxResourceManager.cacheDatasourceFactory(context, httpFactory)
            when (type) {
                C.CONTENT_TYPE_HLS -> {
                    HlsMediaSource.Factory(cacheFactory).createMediaSource(mediaItem)
                }

                C.CONTENT_TYPE_DASH -> {
                    DashMediaSource.Factory(cacheFactory).createMediaSource(mediaItem)
                }

                C.CONTENT_TYPE_SS -> {
                    SsMediaSource.Factory(cacheFactory).createMediaSource(mediaItem)
                }

                C.CONTENT_TYPE_RTSP -> {
                    RtspMediaSource.Factory().createMediaSource(mediaItem)
                }

                else -> {
                    val dataSourceFactory = medxResourceManager.defaultDatasourceFactory(context)
                    ProgressiveMediaSource.Factory(dataSourceFactory)
                        .createMediaSource(mediaItem)
                }
            }
        }
        exoPlayer.setMediaSources(mediaSources)
    }

    private fun inferContentType(mediaItem: MediaItem): Int {
        val localConfiguration = mediaItem.localConfiguration ?: return C.CONTENT_TYPE_OTHER
        val mimeType = localConfiguration.mimeType

        val mimeBasedType = when (mimeType) {
            MimeTypes.APPLICATION_M3U8 -> C.CONTENT_TYPE_HLS
            MimeTypes.APPLICATION_MPD -> C.CONTENT_TYPE_DASH
            MimeTypes.APPLICATION_SS -> C.CONTENT_TYPE_SS
            else -> C.CONTENT_TYPE_OTHER
        }
        if (mimeBasedType != C.CONTENT_TYPE_OTHER) return mimeBasedType

        return Util.inferContentType(localConfiguration.uri)
    }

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