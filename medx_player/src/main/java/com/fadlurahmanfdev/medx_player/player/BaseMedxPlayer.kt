package com.fadlurahmanfdev.medx_player.player

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import com.fadlurahmanfdev.medx_player.MedxResourceManager
import com.fadlurahmanfdev.medx_player.base.IMedxPlayer
import com.fadlurahmanfdev.medx_player.base.IMedxPlayerListener
import com.fadlurahmanfdev.medx_player.base.IMedxResourceManager
import com.fadlurahmanfdev.medx_player.data.enums.MedxPlayerState
import com.fadlurahmanfdev.medx_player.enums.MedxPlaybackAction
import com.fadlurahmanfdev.medx_player.utilities.MedxPlayerLogger

/**
 * Base class for playing an audio from remote, resources, etc.
 * */
abstract class BaseMedxPlayer(private val context: Context) : IMedxPlayer,
    Player.Listener {
    override val medxResourceManager: IMedxResourceManager = MedxResourceManager()
    override lateinit var exoPlayer: ExoPlayer

    val isPlaying: Boolean get() = exoPlayer.isPlaying
    override var _duration: Long = 0L

    /**
     * Duration of audio.
     *
     * The duration of audio will be available when [MedxPlayerState] is [MedxPlayerState.READY]
     * otherwise it will always return 0
     * */
    override val duration: Long
        get() = _duration
    override var _position: Long = 0L

    /**
     * Position of currently audio playing.
     *
     * The position of audio fetched from observe audio position by calling [listenPosition].
     * By default, it will listen an audio position after playing an audio.
     * */
    override val position: Long
        get() = _position


    override var _medxPlayerState: MedxPlayerState = MedxPlayerState.IDLE

    /**
     * The player state of audio player (e.g., [MedxPlayerState.IDLE], [MedxPlayerState.PLAYING], [MedxPlayerState.BUFFERING], etc).
     *
     * @see MedxPlayerState
     * */
    override val medxPlayerState: MedxPlayerState
        get() = _medxPlayerState

    override var listener: IMedxPlayerListener? = null

    private val handler = Handler(Looper.getMainLooper())
    private val audioPositionRunnable = object : Runnable {
        override fun run() {
            if (exoPlayer.currentPosition > 0 && position != exoPlayer.currentPosition) {
                _position = exoPlayer.currentPosition
                listener?.onPositionChanged(position)
            }
            handler.postDelayed(this, 500)
        }
    }

    override fun addListener(listener: IMedxPlayerListener) {
        this.listener = listener
    }

    override fun removeListener() {
        this.listener = null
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
        _position = position
        listener?.onPositionChanged(position)
    }

    @OptIn(UnstableApi::class)
    override fun setMediaItems(mediaItems: List<MediaItem>) {
        val mediaSources = arrayListOf<MediaSource>()
        repeat(mediaItems.size) { index ->
            val mediaItem = mediaItems[index]
            val dataSourceFactory: DataSource.Factory
            val mediaSource: MediaSource
            when (mediaItem.localConfiguration?.uri?.scheme) {
                "http", "https" -> {
                    dataSourceFactory =
                        medxResourceManager.httpDatasourceFactory()
                    val cacheDataSourceFactory =
                        medxResourceManager.cacheDatasourceFactory(context, dataSourceFactory)
                    mediaSource =
                        ProgressiveMediaSource.Factory(cacheDataSourceFactory)
                            .createMediaSource(mediaItem)
                }

                "android.resource" -> {
                    dataSourceFactory =
                        medxResourceManager.rawDatasourceFactory(context)
                    mediaSource =
                        ProgressiveMediaSource.Factory(dataSourceFactory)
                            .createMediaSource(mediaItem)
                }

                "file" -> {
                    dataSourceFactory =
                        medxResourceManager.fileDatasourceFactory()
                    mediaSource =
                        ProgressiveMediaSource.Factory(dataSourceFactory)
                            .createMediaSource(mediaItem)
                }

                else -> {
                    dataSourceFactory =
                        medxResourceManager.defaultDatasourceFactory(context)
                    mediaSource =
                        ProgressiveMediaSource.Factory(dataSourceFactory)
                            .createMediaSource(mediaItem)
                }
            }
            mediaSources.add(mediaSource)
        }
        exoPlayer.setMediaSources(mediaSources)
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
        listener?.onPlaybackActionChanged(MedxPlaybackAction.PAUSE)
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
     * resume an audio that currently playing.
     *
     * */
    override fun resume() {
        listener?.onPlaybackActionChanged(MedxPlaybackAction.RESUME)
        exoPlayer.play()
        listenPosition()
    }

    /**
     * stop an audio that currently playing.
     *
     * */
    override fun stop() {
        listener?.onPlaybackActionChanged(MedxPlaybackAction.STOP)
        removeListenerPosition()
        exoPlayer.stop()
        updatePosition(0L)
    }

    /**
     * check if the player has previous media item
     * */
    override fun hasPreviousMediaItem(): Boolean = exoPlayer.hasPreviousMediaItem()

    /**
     * skip to previous media item if there is any previous media item.
     *
     * to enable skip to previous media item, add multiple audio when play an audio
     *
     * @see playMedia
     * @author @fadlurahmanfdev - Taufik Fadlurahman Fajari
     * */
    override fun skipToPreviousMediaItem() {
        if (hasPreviousMediaItem()) {
            exoPlayer.seekToPreviousMediaItem()
            updatePosition(0L)
        } else {
            Log.i(
                this::class.java.simpleName,
                "Medx-LOG %%% - unable to skip to previous item because the player didnt have previous media item"
            )
        }
    }

    /**
     * check if the player has next media item
     * */
    override fun hasNextMediaItem(): Boolean = exoPlayer.hasNextMediaItem()

    /**
     * skip to next media item if there is any next media item
     *
     * to enable skip to next media item, add multiple audio when play an audio
     *
     * @see playMedia
     * @author @fadlurahmanfdev - Taufik Fadlurahman Fajari
     * */
    override fun skipToNextMediaItem() {
        if (hasNextMediaItem()) {
            exoPlayer.seekToNextMediaItem()
            updatePosition(0L)
        } else {
            Log.i(
                this::class.java.simpleName,
                "Medx-LOG %%% - unable to skip to next item because the player didnt have next media item"
            )
        }
    }

    /**
     * seek to specific position.
     *
     * @param position the position want to be jumped in.
     *
     * */
    override fun seekToPosition(position: Long) {
        exoPlayer.seekTo(position)
        updatePosition(position)
    }

    /**
     * release audio player instance.
     *
     * */
    override fun release() {
        stop()
        exoPlayer.release()
    }

    /**
     * Triggered when audio player state changed.
     *
     * @param state the state of audio player
     * */
    override fun onPlayerStateChanged(state: MedxPlayerState) {
        if (medxPlayerState != state) {
            _medxPlayerState = state
            listener?.onPlayerStateChanged(state)
            MedxPlayerLogger.info(
                this::class.java.simpleName,
                "player state changed into $medxPlayerState"
            )
        }
    }

    override fun onPlaybackStateChanged(playbackState: Int) {
        super.onPlaybackStateChanged(playbackState)
        MedxPlayerLogger.info(
            this::class.java.simpleName,
            "playback state changed into $playbackState"
        )
        when (playbackState) {
            Player.STATE_IDLE -> {
                updatePosition(0L)
                onPlayerStateChanged(MedxPlayerState.IDLE)
            }

            Player.STATE_BUFFERING -> {
                onPlayerStateChanged(MedxPlayerState.BUFFERING)
            }

            Player.STATE_READY -> {
                _duration = exoPlayer.duration
                listener?.onDurationChanged(duration)
                onPlayerStateChanged(MedxPlayerState.READY)
            }

            Player.STATE_ENDED -> {
                onPlayerStateChanged(MedxPlayerState.ENDED)
            }
        }
    }

    override fun onIsPlayingChanged(isPlaying: Boolean) {
        super.onIsPlayingChanged(isPlaying)
        println("MASUK BASEMEDX MEDIA PLAYER $isPlaying")
        listener?.onIsPlayingChanged(isPlaying)
    }

    override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) {
        super.onMediaMetadataChanged(mediaMetadata)
        listener?.onMediaMetadataChanged(mediaMetadata)
    }
}