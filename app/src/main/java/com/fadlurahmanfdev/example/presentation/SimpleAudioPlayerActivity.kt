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
import com.fadlurahmanfdev.example.R
import com.fadlurahmanfdev.example.utilities.ExampleSongAssetParser
import com.fadlurahmanfdev.medx_player.api.MedxAudioPlayer
import com.fadlurahmanfdev.medx_player.base.IMedxPlayerListener
import com.fadlurahmanfdev.medx_player.utilities.MedxPlayerUtilities

class SimpleAudioPlayerActivity : AppCompatActivity(), IMedxPlayerListener {
    lateinit var medxAudioPlayer: MedxAudioPlayer

    lateinit var seekBar: SeekBar

    lateinit var ivPrevious: ImageView
    lateinit var ivPlay: ImageView
    lateinit var ivStop: ImageView
    lateinit var ivNext: ImageView

    lateinit var tvProgress: TextView
    lateinit var tvDuration: TextView

    private lateinit var mediaItems: List<MediaItem>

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
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        medxAudioPlayer = MedxAudioPlayer(this)
        medxAudioPlayer.initialize()

        val networkItems = ExampleSongAssetParser.parseMediaItems(this)
        mediaItems = if (networkItems.isNotEmpty()) {
            networkItems
        } else {
            listOf(
                MediaItem.Builder()
                    .setUri("https://www.bensound.com/bensound-music/bensound-acousticbreeze.mp3".toUri())
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle("Acoustic Breeze")
                            .setArtist("Bensound")
                            .setArtworkUri(Uri.parse("https://www.bensound.com/bensound-img/acousticbreeze.jpg"))
                            .setMediaType(MediaMetadata.MEDIA_TYPE_MUSIC)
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
                            .setArtworkUri("https://www.bensound.com/bensound-img/creativeminds.jpg".toUri())
                            .setMediaType(MediaMetadata.MEDIA_TYPE_MUSIC)
                            .build()
                    )
                    .build(),
            )
        }

        ivPlay.setOnClickListener {
            println("MASUK isPlaying: ${medxAudioPlayer.isPlaying}")
            if (medxAudioPlayer.isPlaying) {
                medxAudioPlayer.pause()
            } else {
                medxAudioPlayer.play()
            }
        }

        ivPrevious.setOnClickListener {
            if (medxAudioPlayer.position >= 3L) {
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
        medxAudioPlayer.addListener(this)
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

    override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) {
        super.onMediaMetadataChanged(mediaMetadata)
        tvDuration.text = MedxPlayerUtilities.formatDuration(medxAudioPlayer.duration)
    }

    override fun onDurationChanged(duration: Long) {
        super.onDurationChanged(duration)
        seekBar.max = duration.toInt()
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
}