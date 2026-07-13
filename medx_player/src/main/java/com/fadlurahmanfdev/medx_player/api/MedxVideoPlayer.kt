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
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.util.Util
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.MediaSource
import com.fadlurahmanfdev.medx_player.internal.media_source.MedxResourceManager
import com.fadlurahmanfdev.medx_player.internal.media_source.IMedxResourceManager
import com.fadlurahmanfdev.medx_player.api.IMedxPlayer
import com.fadlurahmanfdev.medx_player.core.MedxPlayerStateMapper
import com.fadlurahmanfdev.medx_player.model.VideoQuality

class MedxVideoPlayer(
    val context: Context,
    private val medxResourceManager: IMedxResourceManager = MedxResourceManager()
) : IMedxPlayer, Player.Listener {
    private val appContext = context.applicationContext
    var exoPlayer: ExoPlayer = ExoPlayer.Builder(appContext).build()
    private var _position: Long = 0L
    override val position: Long
        get() = _position
    private var _duration: Long = 0L
    override val duration: Long
        get() = _duration
    override val isPlaying: Boolean
        get() = exoPlayer.isPlaying

    private var listener: Listener? = null

    private val handler = Handler(Looper.getMainLooper())

    private val positionRunnable = object : Runnable {
        override fun run() {
            _position = exoPlayer.currentPosition
            listener?.onPositionChanged(position)
            handler.postDelayed(this, 500)
        }
    }

    private var trackQualities = arrayListOf<VideoQuality>()
    private var selectedQualityOverride: VideoQuality? = null

    fun addListener(listener: Listener) {
        this.listener = listener
    }

    override fun initialize() {
        exoPlayer = ExoPlayer.Builder(appContext).build()
        exoPlayer.removeListener(this)
        exoPlayer.addListener(this)
    }

    @UnstableApi
    override fun setMediaSources(mediaSources: List<MediaSource>) =
        exoPlayer.setMediaSources(mediaSources)

    @UnstableApi
    override fun addMediaSources(mediaSources: List<MediaSource>) =
        exoPlayer.addMediaSources(mediaSources)

    override fun setMediaItems(mediaItems: List<MediaItem>) = exoPlayer.setMediaItems(mediaItems)

    @UnstableApi
    override fun addMediaItems(mediaItems: List<MediaItem>) {
        val mediaSources: List<MediaSource> = mediaItems.map { mediaItem ->
            medxResourceManager.convertMediaItemToMediaSource(appContext, mediaItem)
        }
        exoPlayer.addMediaSources(mediaSources)
    }

    private fun listenPosition() {
        handler.removeCallbacks(positionRunnable)
        handler.postDelayed(positionRunnable, 250)
    }

    override fun prepare(playWhenReady: Boolean) {
        exoPlayer.playWhenReady = playWhenReady
        exoPlayer.prepare()

        if (playWhenReady) {
            listenPosition()
        }
    }

    override fun play() = exoPlayer.play()

    override fun pause() {
        exoPlayer.pause()
        handler.removeCallbacks(positionRunnable)
    }

    override fun stop() {
        exoPlayer.stop()
        handler.removeCallbacks(positionRunnable)
    }

    override fun release() {
        exoPlayer.removeListener(this)
        exoPlayer.release()
        listener = null
        trackQualities.clear()
        selectedQualityOverride = null
        _position = 0L
        _duration = 0L
    }

    override fun seekTo(positionMs: Long) = exoPlayer.seekTo(positionMs)
    override fun seekTo(mediaItemIndex: Int, positionMs: Long) =
        exoPlayer.seekTo(mediaItemIndex, positionMs)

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

    override fun onTracksChanged(tracks: Tracks) {
        super.onTracksChanged(tracks)

        val discoveredQualities = arrayListOf<VideoQuality>()
        tracks.groups.forEach { group ->
            if (group.type == C.TRACK_TYPE_VIDEO) {
                for (i in 0 until group.length) {
                    if (!group.isTrackSupported(i)) continue

                    val format = group.getTrackFormat(i)
                    discoveredQualities.add(
                        VideoQuality(format = format, trackGroup = group.mediaTrackGroup, index = i)
                    )
                }
            } else if (group.type == C.TRACK_TYPE_TEXT) {
                for (i in 0 until group.length) {
                    if (!group.isTrackSupported(i)) continue

                    val format = group.getTrackFormat(i)
                    println("masuk language: ${format.language}")
                    println("masuk label: ${format.label}")
                    println("masuk sampleMimeType: ${format.sampleMimeType}")
                    println("masuk isTrackSelected: ${group.isTrackSelected(i)}")
                    println("masuk isTrackSupported: ${group.isTrackSupported(i)}")
                }
            }
        }

        trackQualities = ArrayList(
            discoveredQualities.sortedWith(
                compareByDescending<VideoQuality> { it.format.height }
                    .thenByDescending { it.format.bitrate }
            )
        )

        selectedQualityOverride = selectedQualityOverride?.let { selected ->
            trackQualities.find { isSameQuality(it, selected) }
        }

        listener?.onQualityTrackChanged(trackQualities)
        listener?.onQualityChanged(selectedQualityOverride)
    }

    override fun onPlaybackStateChanged(playbackState: Int) {
        super.onPlaybackStateChanged(playbackState)
        if (playbackState == Player.STATE_READY) {
            _duration = exoPlayer.duration
            listener?.onDurationChanged(duration)
        }
        listener?.onPlayerStateChanged(MedxPlayerStateMapper.fromPlaybackState(playbackState))
    }

    override fun onIsPlayingChanged(isPlaying: Boolean) {
        super.onIsPlayingChanged(isPlaying)
        listener?.onIsPlayingChanged(isPlaying)
    }

    fun getAvailableVideoQualities(): List<VideoQuality> = trackQualities.toList()

    fun getSelectedVideoQuality(): VideoQuality? = selectedQualityOverride

    fun selectVideoQuality(quality: VideoQuality) {
        val override = TrackSelectionOverride(
            quality.trackGroup,
            listOf(quality.index)
        )
        exoPlayer.trackSelectionParameters =
            exoPlayer.trackSelectionParameters
                .buildUpon()
                .setOverrideForType(override)
                .build()
        selectedQualityOverride = quality
        listener?.onQualityChanged(selectedQualityOverride)
    }

    fun clearVideoQualityOverride() {
        exoPlayer.trackSelectionParameters =
            exoPlayer.trackSelectionParameters
                .buildUpon()
                .clearOverridesOfType(C.TRACK_TYPE_VIDEO)
                .build()
        selectedQualityOverride = null
        listener?.onQualityChanged(null)
    }

    private fun isSameQuality(first: VideoQuality, second: VideoQuality): Boolean {
        return first.index == second.index && first.trackGroup == second.trackGroup
    }

    interface Listener : IMedxPlayerListener {
        fun onQualityTrackChanged(qualities: List<VideoQuality>)
        fun onQualityChanged(selectedQuality: VideoQuality?)
    }
}