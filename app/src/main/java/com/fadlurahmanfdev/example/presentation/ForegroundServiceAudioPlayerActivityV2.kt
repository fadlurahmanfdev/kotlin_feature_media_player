package com.fadlurahmanfdev.example.presentation

import android.content.ComponentName
import android.content.ContentResolver
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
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
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.fadlurahmanfdev.example.R
import com.fadlurahmanfdev.example.domain.service.AppMediaSessionService
import com.fadlurahmanfdev.example.utilities.ExampleSongAssetParser
import com.fadlurahmanfdev.medx_player.data.enums.MedxPlayerState
import com.fadlurahmanfdev.medx_player.utilities.MedxPlayerUtilities
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors

class ForegroundServiceAudioPlayerActivityV2 : AppCompatActivity() {

    lateinit var seekBar: SeekBar

    lateinit var ivPrevious: ImageView
    lateinit var ivPlay: ImageView
    lateinit var ivStop: ImageView
    lateinit var ivNext: ImageView
    lateinit var tvPosition: TextView
    lateinit var tvDuration: TextView

    private lateinit var mediaItems: List<MediaItem>

    lateinit var sessionToken: SessionToken
    lateinit var mediaControllerFuture: ListenableFuture<MediaController>
    lateinit var mediaController: MediaController

    private var duration: Int = 0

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

        sessionToken = SessionToken(
            this,
            ComponentName(this, AppMediaSessionService::class.java)
        )

        mediaControllerFuture = MediaController.Builder(this, sessionToken).buildAsync()

        mediaControllerFuture.addListener({
            mediaController = mediaControllerFuture.get()
            listenPlayer()
            playOrContinueSong()
        }, MoreExecutors.directExecutor())
    }

    private val handler = Handler(Looper.getMainLooper())

    private val positionRunnable = object : Runnable {
        override fun run() {
            if (duration != 0) {
                println("MASUK DURATION ${duration}")
                println("MASUK CURRENT POSITION ${mediaController.currentPosition}")
                seekBar.progress = mediaController.currentPosition.toInt()
            }
            handler.postDelayed(this, 250)
        }
    }

    private fun listenPlayer() {
        mediaController.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                super.onPlaybackStateChanged(playbackState)
                if (playbackState == Player.STATE_READY) {

                }

                when (playbackState) {
                    Player.STATE_READY -> {
                        duration = mediaController.duration.toInt()
                        seekBar.max = duration
                        tvDuration.text = MedxPlayerUtilities.formatDuration(duration.toLong())

                        ivPlay.setImageDrawable(
                            ContextCompat.getDrawable(
                                this@ForegroundServiceAudioPlayerActivityV2,
                                R.drawable.baseline_pause_24
                            )
                        )
                    }

                    else -> {
                        ivPlay.setImageDrawable(
                            ContextCompat.getDrawable(
                                this@ForegroundServiceAudioPlayerActivityV2,
                                R.drawable.baseline_play_arrow_24
                            )
                        )
                    }
                }
            }
        })

        handler.postDelayed(positionRunnable, 250)
    }

    private fun playOrContinueSong() {
        Log.d(
            this::class.java.simpleName,
            "[Example-LOG-%%%] mediaController.isPlaying: ${mediaController.isPlaying}"
        )
        Log.d(
            this::class.java.simpleName,
            "[Example-LOG-%%%] mediaController.isConnected: ${mediaController.isConnected}"
        )
        Log.d(
            this::class.java.simpleName,
            "[Example-LOG-%%%] mediaController.currentPosition: ${mediaController.currentPosition}"
        )

        mediaController.addMediaItems(mediaItems)
        mediaController.playWhenReady = true
        mediaController.prepare()
    }
}