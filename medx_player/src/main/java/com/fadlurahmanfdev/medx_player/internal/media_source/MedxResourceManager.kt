package com.fadlurahmanfdev.medx_player.internal.media_source

import android.content.Context
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.util.Util
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.FileDataSource
import androidx.media3.datasource.RawResourceDataSource
import androidx.media3.datasource.cache.CacheDataSink
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.exoplayer.dash.DashMediaSource
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.rtsp.RtspMediaSource
import androidx.media3.exoplayer.smoothstreaming.SsMediaSource
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import com.fadlurahmanfdev.medx_player.internal.cache.MedxCacheUtilities

@UnstableApi
class MedxResourceManager : IMedxResourceManager {
    private val mediaSourceFactories = mutableMapOf<Int, IMedxMediaSourceFactory>()

    init {
        registerDefaultMediaSourceFactories()
    }

    @UnstableApi
    private fun registerDefaultMediaSourceFactories() {
        registerMediaSourceFactory(C.CONTENT_TYPE_HLS) { mediaItem, cacheFactory ->
            HlsMediaSource.Factory(cacheFactory).createMediaSource(mediaItem)
        }
        registerMediaSourceFactory(C.CONTENT_TYPE_DASH) { mediaItem, cacheFactory ->
            DashMediaSource.Factory(cacheFactory).createMediaSource(mediaItem)
        }
        registerMediaSourceFactory(C.CONTENT_TYPE_SS) { mediaItem, cacheFactory ->
            SsMediaSource.Factory(cacheFactory).createMediaSource(mediaItem)
        }
        registerMediaSourceFactory(C.CONTENT_TYPE_RTSP) { mediaItem, _ ->
            RtspMediaSource.Factory().createMediaSource(mediaItem)
        }
    }

    override fun registerMediaSourceFactory(contentType: Int, factory: IMedxMediaSourceFactory) {
        mediaSourceFactories[contentType] = factory
    }

    override fun unregisterMediaSourceFactory(contentType: Int) {
        mediaSourceFactories.remove(contentType)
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

    override fun convertMediaItemToMediaSource(
        context: Context,
        mediaItem: MediaItem
    ): MediaSource {
        val type = inferContentType(mediaItem)
        val httpFactory = httpDatasourceFactory()
        val cacheFactory = cacheDatasourceFactory(context, httpFactory)
        val factory = mediaSourceFactories[type]
        if (factory != null) {
            return factory.create(mediaItem, cacheFactory)
        }

        val dataSourceFactory = defaultDatasourceFactory(context)
        return ProgressiveMediaSource.Factory(dataSourceFactory)
            .createMediaSource(mediaItem)
    }
    /**
     * Create Default Datasource Factory.
     *
     * Used for performing audio player from default datasource.
     * */
    override fun defaultDatasourceFactory(context: Context): DefaultDataSource.Factory {
        return DefaultDataSource.Factory(context)
    }

    /**
     * Create HTTP Datasource Factory.
     *
     * Used for performing audio player from HTTP.
     * */
    override fun httpDatasourceFactory(): DefaultHttpDataSource.Factory {
        return DefaultHttpDataSource.Factory()
    }

    /**
     * Create File Datasource Factory.
     *
     * Used for performing audio player from device file.
     * */
    @UnstableApi
    override fun fileDatasourceFactory(): FileDataSource.Factory {
        return FileDataSource.Factory()
    }

    /**
     * Create Raw Datasource Factory.
     *
     * Used for performing audio player from raw resource/directory
     * */
    @UnstableApi
    override fun rawDatasourceFactory(context: Context): DataSource.Factory {
        return DataSource.Factory { RawResourceDataSource(context) }
    }

    /**
     * Create Cache Datasource Factory.
     *
     * Used for performing audio player cached from previous player.
     * */
    @UnstableApi
    override fun cacheDatasourceFactory(
        context: Context,
        dataSourceFactory: DataSource.Factory
    ): CacheDataSource.Factory {
        return CacheDataSource.Factory()
            .setCache(MedxCacheUtilities.getSimpleCache(context))
            .setCacheWriteDataSinkFactory(createCacheDataSinkFactory(context))
            .setCacheReadDataSourceFactory(FileDataSource.Factory())
            .setUpstreamDataSourceFactory(dataSourceFactory)
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
    }

    @UnstableApi
    private fun createCacheDataSinkFactory(context: Context): CacheDataSink.Factory {
        return CacheDataSink.Factory()
            .setCache(MedxCacheUtilities.getSimpleCache(context))
    }
}