package com.fadlurahmanfdev.medx_player.api

import android.content.Context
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
import androidx.media3.exoplayer.dash.DashMediaSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.rtsp.RtspMediaSource
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.exoplayer.smoothstreaming.SsMediaSource
import com.fadlurahmanfdev.medx_player.MedxResourceManager
import com.fadlurahmanfdev.medx_player.base.IMedxResourceManager
import com.fadlurahmanfdev.medx_player.domain.IMedxPlayer
import com.fadlurahmanfdev.medx_player.domain.model.VideoQuality

class MedxVideoPlayer(
    val context: Context,
    private val medxResourceManager: IMedxResourceManager = MedxResourceManager()
) : IMedxPlayer, Player.Listener {
    override var exoPlayer: ExoPlayer = ExoPlayer.Builder(context).build()
    private var _position: Long = 0L
    override val position: Long
        get() = _position
    private var _duration: Long = 0L
    override val duration: Long
        get() = _duration
    override val isPlaying: Boolean
        get() = exoPlayer.isPlaying

    private var listener: Listener? = null

    private var trackQualities = arrayListOf<VideoQuality>()
    private var selectedQualityOverride: VideoQuality? = null

    fun addListener(listener: Listener) {
        this.listener = listener
    }

    override fun initialize() {
        exoPlayer.addListener(this)
    }

    @UnstableApi
    fun addMediaItems(mediaItems: List<MediaItem>) {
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
        exoPlayer.addMediaSources(mediaSources)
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

    override fun prepare(playWhenReady: Boolean) {
        exoPlayer.playWhenReady = playWhenReady
        exoPlayer.prepare()
    }

    override fun play() = exoPlayer.play()

    override fun pause() = exoPlayer.pause()

    override fun stop() = exoPlayer.stop()
    override fun release() = exoPlayer.release()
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

    interface Listener {
        fun onQualityTrackChanged(qualities: List<VideoQuality>)
        fun onQualityChanged(selectedQuality: VideoQuality?)
    }
}