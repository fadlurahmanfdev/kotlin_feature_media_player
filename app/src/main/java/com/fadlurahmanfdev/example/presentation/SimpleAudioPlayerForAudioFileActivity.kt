package com.fadlurahmanfdev.example.presentation

import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.util.UnstableApi
import com.fadlurahmanfdev.example.R
import com.fadlurahmanfdev.medx_player.api.MedxAudioPlayer
import com.fadlurahmanfdev.medx_player.base.IMedxPlayerListener
import com.fadlurahmanfdev.medx_player.data.enums.MedxPlayerState
import com.fadlurahmanfdev.medx_player.utilities.MedxPlayerUtilities

class SimpleAudioPlayerForAudioFileActivity : AppCompatActivity(), IMedxPlayerListener {
    lateinit var medxAudioPlayer: MedxAudioPlayer

    lateinit var seekBar: SeekBar

    lateinit var ivPrevious: ImageView
    lateinit var ivPlay: ImageView
    lateinit var ivStop: ImageView
    lateinit var ivNext: ImageView
    lateinit var tvProgress: TextView
    lateinit var tvDuration: TextView

    private lateinit var mediaItems: ArrayList<MediaItem>

    private var audioState = MedxPlayerState.IDLE

    val audioFilePickerLauncher = registerForActivityResult(ActivityResultContracts.GetMultipleContents()) { uriContents ->
        mediaItems = arrayListOf()
        uriContents.forEach { uriContent ->
            val mediaItem = MediaItem.Builder()
                .setUri(uriContent)
                .setMediaMetadata(
                    MediaMetadata.Builder().setTitle("Uri Content").setArtist("Uri Content Artist")
                        .setMediaType(MediaMetadata.MEDIA_TYPE_AUDIO_BOOK_CHAPTER)
                        .build()
                )
                .build()
            mediaItems.add(mediaItem)
        }

        if (mediaItems.isNotEmpty()) {
            medxAudioPlayer.setMediaItems(mediaItems)
            medxAudioPlayer.prepare(playWhenReady = true)
        }
    }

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
        medxAudioPlayer.addListener(this)

        mediaItems = arrayListOf()

        ivPlay.setOnClickListener {
            when (audioState) {
//                MedxPlayerState.PLAYING -> {
//                    medxAudioPlayer.pause()
//                }

//                MedxPlayerState.PAUSED -> {
//                    medxAudioPlayer.resume()
//                }

                else -> {
                    if (mediaItems.isEmpty()) {
                        audioFilePickerLauncher.launch("audio/*")
                    } else {
                        medxAudioPlayer.setMediaItems(mediaItems)
                        medxAudioPlayer.prepare(playWhenReady = true)
                    }
                }
            }
        }

        ivPrevious.setOnClickListener {
            medxAudioPlayer.seekToPreviousMediaItem()
        }

        ivNext.setOnClickListener {
            medxAudioPlayer.seekToNextMediaItem()
        }

        ivStop.setOnClickListener {
            medxAudioPlayer.stop()
            seekBar.progress = 0
            tvProgress.text = MedxPlayerUtilities.formatDuration(0L)
        }

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    Log.d(
                        this@SimpleAudioPlayerForAudioFileActivity::class.java.simpleName,
                        "on progress changed: $progress"
                    )
                    medxAudioPlayer.seekTo(progress.toLong())
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {

            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {

            }

        })
    }

    override fun onDestroy() {
        super.onDestroy()
        medxAudioPlayer.stop()
        medxAudioPlayer.release()
    }

    override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) {
        super.onMediaMetadataChanged(mediaMetadata)
    }

    override fun onPositionChanged(position: Long) {
        super.onPositionChanged(position)
        seekBar.progress = position.toInt()
        tvProgress.text = MedxPlayerUtilities.formatDuration(position)
    }

    override fun onIsPlayingChanged(isPlaying: Boolean) {
        super.onIsPlayingChanged(isPlaying)
        if(isPlaying){
            ivPlay.setImageDrawable(
                ContextCompat.getDrawable(
                    this,
                    R.drawable.baseline_pause_24
                )
            )
        }else{
            ivPlay.setImageDrawable(
                ContextCompat.getDrawable(
                    this,
                    R.drawable.baseline_play_arrow_24
                )
            )
        }
    }

    override fun onDurationChanged(duration: Long) {
        super.onDurationChanged(duration)
        seekBar.max = duration.toInt()
        tvDuration.text = MedxPlayerUtilities.formatDuration(duration)
    }

    override fun onPause() {
        super.onPause()
        medxAudioPlayer.pause()
    }
}