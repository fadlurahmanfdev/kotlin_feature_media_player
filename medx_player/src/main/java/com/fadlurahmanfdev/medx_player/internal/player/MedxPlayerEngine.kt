package com.fadlurahmanfdev.medx_player.internal.player

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.MediaSource
import com.fadlurahmanfdev.medx_player.api.IMedxPlayer
import com.fadlurahmanfdev.medx_player.api.IMedxPlayerListener
import com.fadlurahmanfdev.medx_player.internal.mapper.MedxPlayerStateMapper
import com.fadlurahmanfdev.medx_player.domain.enums.MedxPlaybackAction
import com.fadlurahmanfdev.medx_player.domain.model.VideoQuality

open class MedxPlayerEngine<T: IMedxPlayerListener>(
    open val context: Context,
) : IMedxPlayer, Player.Listener {
    companion object {
        private const val POSITION_UPDATE_INTERVAL_MS: Long = 500
    }

    lateinit var exoPlayer: ExoPlayer
    private var _position: Long = 0L
    override val position: Long
        get() = _position
    private var _duration: Long = 0L
    override val duration: Long
        get() = _duration
    override val isPlaying: Boolean
        get() = exoPlayer.isPlaying

    var listener: T? = null

    private val handler = Handler(Looper.getMainLooper())

    private val positionRunnable = object : Runnable {
        override fun run() {
            _position = exoPlayer.currentPosition
            listener?.onPositionChanged(position)
            handler.postDelayed(this, POSITION_UPDATE_INTERVAL_MS)
        }
    }

    fun initialize(listener: T) {
        if (::exoPlayer.isInitialized) return
        exoPlayer = ExoPlayer.Builder(context).build()
        exoPlayer.addListener(this)
        this.listener = listener
        this.listener?.onPlayerInitialized()
    }

    override fun setMediaItems(mediaItems: List<MediaItem>) = exoPlayer.setMediaItems(mediaItems)

    override fun addMediaItems(mediaItems: List<MediaItem>) = exoPlayer.addMediaItems(mediaItems)

    @UnstableApi
    override fun setMediaSources(mediaSources: List<MediaSource>) =
        exoPlayer.setMediaSources(mediaSources)

    @UnstableApi
    override fun addMediaSources(mediaSources: List<MediaSource>) =
        exoPlayer.addMediaSources(mediaSources)

    private fun listenPosition() {
        handler.removeCallbacks(positionRunnable)
        handler.postDelayed(positionRunnable, POSITION_UPDATE_INTERVAL_MS)
    }

    private fun stopListenPosition() {
        handler.removeCallbacks(positionRunnable)
    }

    override fun prepare(playWhenReady: Boolean) {
        listener?.onPlaybackActionChanged(MedxPlaybackAction.PREPARE)
        exoPlayer.playWhenReady = playWhenReady
        exoPlayer.prepare()

        if (playWhenReady) {
            listenPosition()
        } else {
            stopListenPosition()
        }
    }

    override fun play() {
        listener?.onPlaybackActionChanged(MedxPlaybackAction.PLAY)
        if (exoPlayer.playbackState == Player.STATE_IDLE) {
            prepare(playWhenReady = true)
        } else if(exoPlayer.playbackState == Player.STATE_READY) {
            exoPlayer.play()
        }
        listenPosition()
    }

    override fun pause() {
        listener?.onPlaybackActionChanged(MedxPlaybackAction.PAUSE)
        exoPlayer.pause()
        stopListenPosition()
    }

    override fun stop() {
        listener?.onPlaybackActionChanged(MedxPlaybackAction.STOP)
        exoPlayer.stop()
        seekTo(0)
        stopListenPosition()
    }

    override fun release() {
        if (!::exoPlayer.isInitialized) return
        stop()
        exoPlayer.release()
        listener?.onPlayerReleased()
        listener = null
    }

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
        Log.e(this::class.java.simpleName, "[Medx-LOG-%%%]: MASUK onPlayerError: $error")
    }

    override fun onPlayerErrorChanged(error: PlaybackException?) {
        super.onPlayerErrorChanged(error)
        Log.e(this::class.java.simpleName, "[Medx-LOG-%%%]: MASUK onPlayerErrorChanged: $error")
    }

    override fun onIsPlayingChanged(isPlaying: Boolean) {
        super.onIsPlayingChanged(isPlaying)
        listener?.onIsPlayingChanged(isPlaying)
    }

    override fun onPlaybackStateChanged(playbackState: Int) {
        super.onPlaybackStateChanged(playbackState)
        when (playbackState) {
            Player.STATE_READY -> {
                _duration = exoPlayer.duration
                listener?.onDurationChanged(duration)
            }

            else -> {}
        }

        listener?.onPlayerStateChanged(MedxPlayerStateMapper.fromPlaybackState(playbackState))
    }

    override fun onTracksChanged(tracks: Tracks) {
        super.onTracksChanged(tracks)
        listener?.onTracksChanged(tracks)
    }

//    override fun onTracksChanged(tracks: Tracks) {
//        super.onTracksChanged(tracks)
//
//        val discoveredQualities = arrayListOf<VideoQuality>()
//        tracks.groups.forEach { group ->
//            if (group.type == C.TRACK_TYPE_VIDEO) {
//                for (i in 0 until group.length) {
//                    if (!group.isTrackSupported(i)) continue
//
//                    val format = group.getTrackFormat(i)
//                    discoveredQualities.add(
//                        VideoQuality(format = format, trackGroup = group.mediaTrackGroup, index = i)
//                    )
//                }
//            } else if (group.type == C.TRACK_TYPE_TEXT) {
//                for (i in 0 until group.length) {
//                    if (!group.isTrackSupported(i)) continue
//
//                    val format = group.getTrackFormat(i)
//                    println("masuk language: ${format.language}")
//                    println("masuk label: ${format.label}")
//                    println("masuk sampleMimeType: ${format.sampleMimeType}")
//                    println("masuk isTrackSelected: ${group.isTrackSelected(i)}")
//                    println("masuk isTrackSupported: ${group.isTrackSupported(i)}")
//                }
//            }
//        }
//
//        val trackQualities = ArrayList(
//            discoveredQualities.sortedWith(
//                compareByDescending<VideoQuality> { it.format.height }
//                    .thenByDescending { it.format.bitrate }
//            )
//        )
//
//        selectedQualityOverride = selectedQualityOverride?.let { selected ->
//            trackQualities.find { isSameQuality(it, selected) }
//        }
//
//        listener?.onQualityTrackChanged(trackQualities)
//        listener?.onQualityChanged(selectedQualityOverride)
//    }
}