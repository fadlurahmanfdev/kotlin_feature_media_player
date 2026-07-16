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
import com.fadlurahmanfdev.medx_player.internal.logger.MedxPlayerLogger

internal class MedXResourceManager {
    private val mediaSourceFactories = mutableMapOf<Int, MedXMediaSourceFactory>()

    @UnstableApi
    fun initialize() {
        MedxPlayerLogger.info(this::class.java.simpleName, "initialize media source factories")
        registerDefaultMediaSourceFactories()
    }

    @UnstableApi
    private fun registerDefaultMediaSourceFactories() {
        registerMediaSourceFactory(C.CONTENT_TYPE_HLS, object : MedXMediaSourceFactory {
            override fun create(
                mediaItem: MediaItem,
                cacheDataSourceFactory: CacheDataSource.Factory
            ): MediaSource {
                return HlsMediaSource.Factory(cacheDataSourceFactory).createMediaSource(mediaItem)
            }
        })


        registerMediaSourceFactory(C.CONTENT_TYPE_DASH, object : MedXMediaSourceFactory {
            override fun create(
                mediaItem: MediaItem,
                cacheDataSourceFactory: CacheDataSource.Factory
            ): MediaSource {
                return DashMediaSource.Factory(cacheDataSourceFactory).createMediaSource(mediaItem)
            }
        })

        registerMediaSourceFactory(C.CONTENT_TYPE_SS, object : MedXMediaSourceFactory {
            override fun create(
                mediaItem: MediaItem,
                cacheDataSourceFactory: CacheDataSource.Factory
            ): MediaSource {
                return SsMediaSource.Factory(cacheDataSourceFactory).createMediaSource(mediaItem)
            }
        })


        registerMediaSourceFactory(C.CONTENT_TYPE_RTSP, object : MedXMediaSourceFactory {
            override fun create(
                mediaItem: MediaItem,
                cacheDataSourceFactory: CacheDataSource.Factory
            ): MediaSource {
                return RtspMediaSource.Factory().createMediaSource(mediaItem)
            }
        })
    }

    fun registerMediaSourceFactory(contentType: Int, factory: MedXMediaSourceFactory) {
        MedxPlayerLogger.debug(
            this::class.java.simpleName,
            "registerMediaSourceFactory contentType=$contentType"
        )
        mediaSourceFactories[contentType] = factory
    }

    fun unregisterMediaSourceFactory(contentType: Int) {
        MedxPlayerLogger.debug(
            this::class.java.simpleName,
            "unregisterMediaSourceFactory contentType=$contentType"
        )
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

    @UnstableApi
    fun convertMediaItemToMediaSource(
        context: Context,
        mediaItem: MediaItem
    ): MediaSource {
        val type = inferContentType(mediaItem)
        MedxPlayerLogger.info(
            this::class.java.simpleName,
            "convertMediaItemToMediaSource contentType=$type uri=${mediaItem.localConfiguration?.uri}"
        )
        val httpFactory = httpDatasourceFactory()
        val cacheFactory = cacheDatasourceFactory(context, httpFactory)
        val factory = mediaSourceFactories[type]
        if (factory != null) {
            return factory.create(mediaItem, cacheFactory)
        }
        MedxPlayerLogger.debug(
            this::class.java.simpleName,
            "fallback to ProgressiveMediaSource for contentType=$type"
        )

        val dataSourceFactory = defaultDatasourceFactory(context)
        return ProgressiveMediaSource.Factory(dataSourceFactory)
            .createMediaSource(mediaItem)
    }

    fun defaultDatasourceFactory(context: Context): DefaultDataSource.Factory {
        return DefaultDataSource.Factory(context)
    }

    fun httpDatasourceFactory(): DefaultHttpDataSource.Factory {
        return DefaultHttpDataSource.Factory()
    }

    @UnstableApi
    fun fileDatasourceFactory(): FileDataSource.Factory {
        return FileDataSource.Factory()
    }

    @UnstableApi
    fun rawDatasourceFactory(context: Context): DataSource.Factory {
        return DataSource.Factory { RawResourceDataSource(context) }
    }

    @UnstableApi
    fun cacheDatasourceFactory(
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