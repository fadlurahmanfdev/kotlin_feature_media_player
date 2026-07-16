package com.fadlurahmanfdev.example.presentation

import android.content.ContentResolver
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.util.UnstableApi
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.fadlurahmanfdev.example.R
import com.fadlurahmanfdev.example.utilities.ExampleSongAssetParser
import com.fadlurahmanfdev.medx_player.api.IMedXPlayerListener
import com.fadlurahmanfdev.medx_player.api.MedXAudioPlayer
import com.fadlurahmanfdev.medx_player.internal.utils.MedxPlayerUtilities

class SimpleAudioPlayerActivity : AppCompatActivity(), IMedXPlayerListener {
    lateinit var medxAudioPlayer: MedXAudioPlayer

    lateinit var seekBar: SeekBar

    lateinit var ivPrevious: ImageView
    lateinit var ivPlay: ImageView
    lateinit var ivStop: ImageView
    lateinit var ivNext: ImageView

    lateinit var tvProgress: TextView
    lateinit var tvDuration: TextView
    lateinit var tvCurrentTrackId: TextView
    lateinit var tvCurrentTrackTitle: TextView
    lateinit var tvCurrentTrackArtist: TextView
    lateinit var tvCurrentTrackCollection: TextView
    lateinit var rvQueueSong: RecyclerView

    private lateinit var mediaItems: List<MediaItem>
    private lateinit var queueSongAdapter: QueueSongAdapter

    @UnstableApi
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_audio_player)
        seekBar = findViewById(R.id.seekbar)
        ivPrevious = findViewById(R.id.iv_previous)
        ivPlay = findViewById(R.id.iv_play)
        ivStop = findViewById(R.id.iv_stop)
        ivNext = findViewById(R.id.iv_next)
        tvProgress = findViewById(R.id.tv_progress)
        tvDuration = findViewById(R.id.tv_duration)
        tvCurrentTrackId = findViewById(R.id.tv_current_track_id)
        tvCurrentTrackTitle = findViewById(R.id.tv_current_track_title)
        tvCurrentTrackArtist = findViewById(R.id.tv_current_track_artist)
        tvCurrentTrackCollection = findViewById(R.id.tv_current_track_collection)
        rvQueueSong = findViewById(R.id.rv_queue_song)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        setupQueueRecycler()

        medxAudioPlayer = MedXAudioPlayer(this)
        medxAudioPlayer.initialize(this)

        val networkItems = ExampleSongAssetParser.parseMediaItems(this)
        mediaItems = if (networkItems.isNotEmpty()) {
            networkItems
        } else {
            listOf(
                MediaItem.Builder()
                    .setMediaId("bensound-acoustic-breeze")
                    .setUri("https://www.bensound.com/bensound-music/bensound-acousticbreeze.mp3".toUri())
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle("Acoustic Breeze")
                            .setArtist("Bensound")
                            .setAlbumTitle("Bensound Collection")
                            .setArtworkUri(Uri.parse("https://www.bensound.com/bensound-img/acousticbreeze.jpg"))
                            .setMediaType(MediaMetadata.MEDIA_TYPE_MUSIC)
                            .build()
                    )
                    .build(),
                MediaItem.Builder()
                    .setMediaId("bensound-creative-minds")
                    .setUri(
                        Uri.Builder().scheme(ContentResolver.SCHEME_ANDROID_RESOURCE)
                            .path(R.raw.bensound_creativeminds.toString()).build()
                    )
                    .setMediaMetadata(
                        MediaMetadata.Builder().setTitle("Creative Minds").setArtist("Bensound")
                            .setAlbumTitle("Bensound Collection")
                            .setArtworkUri("https://www.bensound.com/bensound-img/creativeminds.jpg".toUri())
                            .setMediaType(MediaMetadata.MEDIA_TYPE_MUSIC)
                            .build()
                    )
                    .build(),
            )
        }

        ivPlay.setOnClickListener {
            if (medxAudioPlayer.isPlaying) {
                medxAudioPlayer.pause()
            } else {
                medxAudioPlayer.play()
            }
        }

        ivPrevious.setOnClickListener {
            if (medxAudioPlayer.position >= 3000L) {
                medxAudioPlayer.seekTo(0L)
            } else if (medxAudioPlayer.hasPreviousMediaItem()) {
                medxAudioPlayer.seekToPreviousMediaItem()
            }
        }

        ivNext.setOnClickListener {
            if (medxAudioPlayer.hasNextMediaItem()) {
                medxAudioPlayer.seekToNextMediaItem()
            } else {
                medxAudioPlayer.seekTo(0, 0)
            }
        }

        ivStop.setOnClickListener {
            medxAudioPlayer.stop()
        }

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    medxAudioPlayer.seekTo(progress.toLong())
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {

            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {

            }

        })

        medxAudioPlayer.setMediaItems(mediaItems)
        renderQueue(mediaItems, 0)
        renderCurrentTrack(mediaItems.firstOrNull(), resolveUniqueIdentifier(mediaItems.firstOrNull(), 0))
        medxAudioPlayer.prepare(playWhenReady = true)
    }

    override fun onDestroy() {
        super.onDestroy()
        medxAudioPlayer.stop()
        medxAudioPlayer.release()
    }

    override fun onIsPlayingChanged(isPlaying: Boolean) {
        super.onIsPlayingChanged(isPlaying)
        if (isPlaying) {
            ivPlay.setImageDrawable(
                ContextCompat.getDrawable(
                    this,
                    R.drawable.baseline_pause_24
                )
            )
        } else {
            ivPlay.setImageDrawable(
                ContextCompat.getDrawable(
                    this,
                    R.drawable.baseline_play_arrow_24
                )
            )
        }
    }

    override fun onCurrentMediaItemChanged(
        mediaItem: MediaItem?,
        mediaItemIndex: Int,
        uniqueIdentifier: String,
    ) {
        super.onCurrentMediaItemChanged(mediaItem, mediaItemIndex, uniqueIdentifier)
        renderCurrentTrack(mediaItem, uniqueIdentifier)
    }

    override fun onQueueChanged(mediaItems: List<MediaItem>, currentMediaItemIndex: Int) {
        super.onQueueChanged(mediaItems, currentMediaItemIndex)
        renderQueue(mediaItems, currentMediaItemIndex)
    }

    override fun onDurationChanged(duration: Long) {
        super.onDurationChanged(duration)
        seekBar.max = duration.toInt()
        tvDuration.text = MedxPlayerUtilities.formatDuration(medxAudioPlayer.duration)
    }

    override fun onPositionChanged(position: Long) {
        super.onPositionChanged(position)
        seekBar.progress = position.toInt()
        val readableTime = MedxPlayerUtilities.formatDuration(position)
        tvProgress.text = readableTime
    }

    override fun onPause() {
        super.onPause()
        medxAudioPlayer.pause()
    }

    private fun renderQueue(mediaItems: List<MediaItem>, currentIndex: Int) {
        queueSongAdapter.setQueue(mediaItems, currentIndex)
        if (currentIndex in mediaItems.indices) {
            rvQueueSong.scrollToPosition(currentIndex)
        }
    }

    private fun renderCurrentTrack(
        mediaItem: MediaItem?,
        uniqueIdentifier: String,
    ) {
        tvCurrentTrackId.text = "Now Playing ID: $uniqueIdentifier"
        tvCurrentTrackTitle.text =
            mediaItem?.mediaMetadata?.title?.toString().orEmpty().ifBlank { "Unknown Title" }
        tvCurrentTrackArtist.text =
            mediaItem?.mediaMetadata?.artist?.toString().orEmpty().ifBlank { "Unknown Artist" }
        tvCurrentTrackCollection.text =
            mediaItem?.mediaMetadata?.albumTitle?.toString().orEmpty()
                .ifBlank { "Unknown Collection" }
    }

    private fun resolveUniqueIdentifier(mediaItem: MediaItem?, mediaItemIndex: Int): String {
        if (mediaItem == null) return "item-$mediaItemIndex"
        if (mediaItem.mediaId.isNotBlank()) return mediaItem.mediaId
        mediaItem.localConfiguration?.uri?.toString()?.let { uri ->
            if (uri.isNotBlank()) return uri
        }
        mediaItem.mediaMetadata.title?.toString()?.let { title ->
            if (title.isNotBlank()) return "${title}-$mediaItemIndex"
        }
        return "item-$mediaItemIndex"
    }

    private fun setupQueueRecycler() {
        queueSongAdapter = QueueSongAdapter { clickedIndex ->
            medxAudioPlayer.seekTo(clickedIndex, 0L)
            medxAudioPlayer.play()
        }
        rvQueueSong.layoutManager = LinearLayoutManager(this)
        rvQueueSong.adapter = queueSongAdapter
    }
}