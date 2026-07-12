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
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.util.UnstableApi
import com.fadlurahmanfdev.example.R
import com.fadlurahmanfdev.example.domain.service.AppMediaSessionService
import com.fadlurahmanfdev.example.utilities.ExampleSongAssetParser
import com.fadlurahmanfdev.medx_player.api.MedxSessionServiceManager
import com.fadlurahmanfdev.medx_player.base.IMedxPlayerListener
import com.fadlurahmanfdev.medx_player.data.enums.MedxPlayerState
import com.fadlurahmanfdev.medx_player.utilities.MedxPlayerUtilities

class ForegroundServiceAudioPlayerActivityV2 : AppCompatActivity() {

    lateinit var seekBar: SeekBar

    lateinit var ivPrevious: ImageView
    lateinit var ivPlay: ImageView
    lateinit var ivStop: ImageView
    lateinit var ivNext: ImageView
    lateinit var tvPosition: TextView
    lateinit var tvDuration: TextView

    private lateinit var mediaItems: List<MediaItem>

    private var medxSessionServiceManager = MedxSessionServiceManager()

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
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val networkItems = ExampleSongAssetParser.parseMediaItems(this)
        mediaItems = networkItems.ifEmpty {
            listOf(
                MediaItem.Builder()
                    .setUri(Uri.parse("https://www.bensound.com/bensound-music/bensound-acousticbreeze.mp3"))
                    .setMediaMetadata(
                        MediaMetadata.Builder().setTitle("Acoustic Breeze").setArtist("Bensound")
                            .setArtworkUri(Uri.parse("https://www.bensound.com/bensound-img/acousticbreeze.jpg"))
                            .setMediaType(MediaMetadata.MEDIA_TYPE_AUDIO_BOOK_CHAPTER)
                            .build()
                    )
                    .build(),
                MediaItem.Builder()
                    .setUri(
                        Uri.Builder().scheme(ContentResolver.SCHEME_ANDROID_RESOURCE)
                            .path(R.raw.bensound_creativeminds.toString()).build()
                    )
                    .setMediaMetadata(
                        MediaMetadata.Builder().setTitle("Creative Minds").setArtist("Bensound")
                            .setArtworkUri(Uri.parse("https://www.bensound.com/bensound-img/creativeminds.jpg"))
                            .setMediaType(MediaMetadata.MEDIA_TYPE_AUDIO_BOOK_CHAPTER)
                            .build()
                    )
                    .build(),
            )
        }

        ivPlay.setOnClickListener {
            if (medxSessionServiceManager.isPlaying) {
                medxSessionServiceManager.pause()
            } else {
                medxSessionServiceManager.play()
            }
        }

        ivStop.setOnClickListener {
            medxSessionServiceManager.stop()
        }

        ivPrevious.setOnClickListener {
            if (medxSessionServiceManager.mediaController.hasPreviousMediaItem()) {
                medxSessionServiceManager.seekToPreviousMediaItem()
            } else {
                medxSessionServiceManager.seekTo(0)
            }
        }

        ivNext.setOnClickListener {
            if (medxSessionServiceManager.mediaController.hasNextMediaItem()) {
                medxSessionServiceManager.seekTo(0, 0)
            } else {
                medxSessionServiceManager.seekToNextMediaItem()
            }
        }

        medxSessionServiceManager.initialize(
            this,
            mediaPreparationListener = object : MedxSessionServiceManager.MediaPreparationListener {
                override fun onReady() {
                    playOrContinueSong()
                }
            },
            mediaPlayerListener = object : IMedxPlayerListener {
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
            },
            clazz = AppMediaSessionService::class.java,
        )
    }

    private fun playOrContinueSong() {
        medxSessionServiceManager.setMediaItems(mediaItems)
        medxSessionServiceManager.prepare(playWhenReady = true)
    }
}