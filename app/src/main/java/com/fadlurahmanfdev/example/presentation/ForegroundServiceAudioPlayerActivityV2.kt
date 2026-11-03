package com.fadlurahmanfdev.example.presentation

import android.content.ComponentName
import android.content.ContentResolver
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.fadlurahmanfdev.example.R
import com.fadlurahmanfdev.example.domain.service.AppMediaSessionService
import com.fadlurahmanfdev.example.utilities.ExampleSongAssetParser
import com.fadlurahmanfdev.medx_player.api.MedXMediaSessionServicePlayer
import com.fadlurahmanfdev.medx_player.domain.contract.IMedXMediaSessionListener
import com.fadlurahmanfdev.medx_player.api.MedxPlayerUtilities
import com.google.common.util.concurrent.MoreExecutors

class ForegroundServiceAudioPlayerActivityV2 : AppCompatActivity() {

    lateinit var seekBar: SeekBar

    lateinit var ivPrevious: ImageView
    lateinit var ivPlay: ImageView
    lateinit var ivStop: ImageView
    lateinit var ivNext: ImageView
    lateinit var tvPosition: TextView
    lateinit var tvDuration: TextView
    lateinit var tvCurrentTrackId: TextView
    lateinit var tvCurrentTrackTitle: TextView
    lateinit var tvCurrentTrackArtist: TextView
    lateinit var tvCurrentTrackCollection: TextView
    lateinit var rvQueueSong: RecyclerView

    private lateinit var mediaItems: List<MediaItem>
    private lateinit var medXMediaSessionServicePlayer: MedXMediaSessionServicePlayer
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
        tvPosition = findViewById(R.id.tv_progress)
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

        val networkItems = ExampleSongAssetParser.parseMediaItems(this)
        mediaItems = networkItems.ifEmpty {
            listOf(
                MediaItem.Builder()
                    .setMediaId("bensound-acoustic-breeze")
                    .setUri(Uri.parse("https://www.bensound.com/bensound-music/bensound-acousticbreeze.mp3"))
                    .setMediaMetadata(
                        MediaMetadata.Builder().setTitle("Acoustic Breeze").setArtist("Bensound")
                            .setAlbumTitle("Bensound Collection")
                            .setArtworkUri(Uri.parse("https://www.bensound.com/bensound-img/acousticbreeze.jpg"))
                            .setMediaType(MediaMetadata.MEDIA_TYPE_AUDIO_BOOK_CHAPTER)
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
                            .setArtworkUri(Uri.parse("https://www.bensound.com/bensound-img/creativeminds.jpg"))
                            .setMediaType(MediaMetadata.MEDIA_TYPE_AUDIO_BOOK_CHAPTER)
                            .build()
                    )
                    .build(),
            )
        }

        ivPlay.setOnClickListener {
            if (medXMediaSessionServicePlayer.isPlaying) {
                medXMediaSessionServicePlayer.pause()
            } else {
                medXMediaSessionServicePlayer.play()
            }
        }

        ivStop.setOnClickListener {
            medXMediaSessionServicePlayer.stop()
        }

        ivPrevious.setOnClickListener {
            if (medXMediaSessionServicePlayer.hasPreviousMediaItem()) {
                medXMediaSessionServicePlayer.seekToPreviousMediaItem()
            } else {
                medXMediaSessionServicePlayer.seekTo(0)
            }
        }

        ivNext.setOnClickListener {
            if (medXMediaSessionServicePlayer.hasNextMediaItem()) {
                medXMediaSessionServicePlayer.seekToNextMediaItem()
            } else {
                medXMediaSessionServicePlayer.seekTo(0, 0)
            }
        }

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(
                p0: SeekBar?,
                positionMs: Int,
                fromUser: Boolean
            ) {
                if(fromUser){
                    medXMediaSessionServicePlayer.seekTo(positionMs.toLong())
                }
            }

            override fun onStartTrackingTouch(p0: SeekBar?) {

            }

            override fun onStopTrackingTouch(p0: SeekBar?) {

            }

        })

        val sessionToken = SessionToken(
            applicationContext,
            ComponentName(applicationContext, AppMediaSessionService::class.java)
        )
        val mediaControllerFuture =
            MediaController.Builder(applicationContext, sessionToken).buildAsync()
        mediaControllerFuture.addListener({
            val mediaController = mediaControllerFuture.get()
            medXMediaSessionServicePlayer =
                MedXMediaSessionServicePlayer(applicationContext, mediaController)
            medXMediaSessionServicePlayer.initialize(
                listener = object : IMedXMediaSessionListener {

                    override fun onPositionChanged(position: Long) {
                        super.onPositionChanged(position)
                        seekBar.progress = position.toInt()
                        tvPosition.text = MedxPlayerUtilities.formatDuration(position)
                    }

                    override fun onDurationChanged(duration: Long) {
                        super.onDurationChanged(duration)
                        seekBar.max = duration.toInt()
                        tvDuration.text = MedxPlayerUtilities.formatDuration(duration)
                    }

                    override fun onIsPlayingChanged(isPlaying: Boolean) {
                        super.onIsPlayingChanged(isPlaying)
                        if (isPlaying) {
                            ivPlay.setImageDrawable(
                                ContextCompat.getDrawable(
                                    this@ForegroundServiceAudioPlayerActivityV2,
                                    R.drawable.baseline_pause_24
                                )
                            )
                        } else {
                            ivPlay.setImageDrawable(
                                ContextCompat.getDrawable(
                                    this@ForegroundServiceAudioPlayerActivityV2,
                                    R.drawable.baseline_play_arrow_24
                                )
                            )
                        }
                    }

                    override fun onCurrentMediaItemChanged(
                        mediaItem: MediaItem?,
                        mediaItemIndex: Int,
                    ) {
                        super.onCurrentMediaItemChanged(mediaItem, mediaItemIndex)
                        renderCurrentTrack(mediaItem, mediaItem?.mediaId ?: "-")
                    }

                    override fun onQueueChanged(
                        mediaItems: List<MediaItem>,
                        currentMediaItemIndex: Int
                    ) {
                        super.onQueueChanged(mediaItems, currentMediaItemIndex)
                        renderQueue(mediaItems, currentMediaItemIndex)
                    }
                },
            )

            playOrContinueSong()
        }, MoreExecutors.directExecutor())

    }

    private fun playOrContinueSong() {
        if (medXMediaSessionServicePlayer.hasMediaItems()) {
            // Session already has media (e.g. user left while playing). Restore UI + position ticks.
            medXMediaSessionServicePlayer.syncPlaybackState()
            return
        }
        medXMediaSessionServicePlayer.setMediaItems(mediaItems)
        renderQueue(mediaItems, 0)
        renderCurrentTrack(
            mediaItems.firstOrNull(),
            mediaItems.firstOrNull()?.mediaId ?: ""
        )
        medXMediaSessionServicePlayer.prepare(playWhenReady = true)
    }

    private fun renderQueue(mediaItems: List<MediaItem>, currentIndex: Int) {
        queueSongAdapter.setQueue(mediaItems, currentIndex)
        if (currentIndex in mediaItems.indices) {
            rvQueueSong.scrollToPosition(currentIndex)
        }
    }

    private fun renderCurrentTrack(mediaItem: MediaItem?, uniqueIdentifier: String) {
        tvCurrentTrackId.text = "Now Playing ID: $uniqueIdentifier"
        tvCurrentTrackTitle.text =
            mediaItem?.mediaMetadata?.title?.toString().orEmpty().ifBlank { "Unknown Title" }
        tvCurrentTrackArtist.text =
            mediaItem?.mediaMetadata?.artist?.toString().orEmpty().ifBlank { "Unknown Artist" }
        tvCurrentTrackCollection.text =
            mediaItem?.mediaMetadata?.albumTitle?.toString().orEmpty()
                .ifBlank { "Unknown Collection" }
    }

    private fun setupQueueRecycler() {
        queueSongAdapter = QueueSongAdapter { clickedIndex ->
            medXMediaSessionServicePlayer.seekTo(clickedIndex, 0L)
            medXMediaSessionServicePlayer.play()
        }
        rvQueueSong.layoutManager = LinearLayoutManager(this)
        rvQueueSong.adapter = queueSongAdapter
    }
}