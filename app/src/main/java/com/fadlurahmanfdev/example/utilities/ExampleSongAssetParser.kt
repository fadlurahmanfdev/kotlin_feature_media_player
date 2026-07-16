package com.fadlurahmanfdev.example.utilities

import android.content.Context
import android.net.Uri
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import org.json.JSONObject

object ExampleSongAssetParser {
    private const val ASSET_FILE_NAME = "example-song-from-network.json"

    fun parseMediaItems(context: Context, limit: Int = 5): List<MediaItem> {
        val json = context.assets.open(ASSET_FILE_NAME).bufferedReader().use { it.readText() }
        val results = JSONObject(json).optJSONArray("results") ?: return emptyList()
        val items = ArrayList<MediaItem>()

        for (index in 0 until results.length()) {
            if (items.size >= limit) break

            val itemJson = results.optJSONObject(index) ?: continue
            val previewUrl = itemJson.optString("previewUrl")
            if (previewUrl.isBlank()) continue

            val title = itemJson.optString("trackName").ifBlank { "Unknown Title" }
            val artist = itemJson.optString("artistName").ifBlank { "Unknown Artist" }
            val collection = itemJson.optString("collectionName").ifBlank { "Unknown Collection" }
            val artworkUrl = itemJson.optString("artworkUrl100")
            val trackId = itemJson.optLong("trackId", index.toLong())

            val builder = MediaItem.Builder()
                .setMediaId(trackId.toString())
                .setUri(previewUrl.toUri())
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(title)
                        .setArtist(artist)
                        .setAlbumTitle(collection)
                        .setMediaType(MediaMetadata.MEDIA_TYPE_MUSIC)
                        .apply {
                            if (artworkUrl.isNotBlank()) {
                                setArtworkUri(Uri.parse(artworkUrl))
                            }
                        }
                        .build()
                )

            items.add(builder.build())
        }

        return items
    }
}
