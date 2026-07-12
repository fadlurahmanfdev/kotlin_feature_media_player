package com.fadlurahmanfdev.example.presentation

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView
import com.fadlurahmanfdev.example.R
import com.fadlurahmanfdev.medx_player.api.MedxVideoPlayer
import com.fadlurahmanfdev.medx_player.domain.model.VideoQuality
import com.fadlurahmanfdev.medx_player.utilities.MedxPlayerUtilities

class SimpleVideoPlayerActivity : AppCompatActivity() {
    private lateinit var medxVideoPlayer: MedxVideoPlayer
    private lateinit var playerView: PlayerView
    private lateinit var seekBar: SeekBar
    private lateinit var tvPosition: TextView
    private lateinit var tvDuration: TextView
    private lateinit var tvCurrentQuality: TextView
    private lateinit var ivPrevious: ImageView
    private lateinit var ivPlay: ImageView
    private lateinit var ivStop: ImageView
    private lateinit var ivNext: ImageView
    private lateinit var ivQuality: ImageView
    private val handler = Handler(Looper.getMainLooper())
    private var isUserSeeking = false
    private var availableQualities: List<VideoQuality> = emptyList()

    private val progressRunnable = object : Runnable {
        override fun run() {
            updatePlayerTime()
            handler.postDelayed(this, 500L)
        }
    }

    @UnstableApi
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_simple_video_player)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        playerView = findViewById<PlayerView>(R.id.playerView)
        seekBar = findViewById(R.id.seekbar)
        tvPosition = findViewById(R.id.tvPosition)
        tvDuration = findViewById(R.id.tvDuration)
        tvCurrentQuality = findViewById(R.id.tvCurrentQuality)
        ivPrevious = findViewById(R.id.ivPrevious)
        ivPlay = findViewById(R.id.ivPlay)
        ivStop = findViewById(R.id.ivStop)
        ivNext = findViewById(R.id.ivNext)
        ivQuality = findViewById(R.id.ivQuality)

        medxVideoPlayer = MedxVideoPlayer(this)
        medxVideoPlayer.addListener(
            object : MedxVideoPlayer.Listener {
                override fun onQualityTrackChanged(qualities: List<VideoQuality>) {
                    availableQualities = qualities
                }

                override fun onQualityChanged(selectedQuality: VideoQuality?) {
                    updateSelectedQualityLabel(selectedQuality)
                }
            }
        )
        medxVideoPlayer.initialize(playWhenReady = true)
        playerView.player = medxVideoPlayer.exoPlayer
        playerView.controllerAutoShow = false
        playerView.useController = false

        medxVideoPlayer.exoPlayer.addListener(
            object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    val duration = medxVideoPlayer.exoPlayer.duration
                    if (duration > 0L) {
                        seekBar.max = duration.toInt()
                        tvDuration.text = MedxPlayerUtilities.formatDuration(duration)
                    }
                    updatePlayPauseIcon()
                }

                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    updatePlayPauseIcon()
                }
            }
        )

        seekBar.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    if (fromUser) {
                        tvPosition.text = MedxPlayerUtilities.formatDuration(progress.toLong())
                    }
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) {
                    isUserSeeking = true
                }

                override fun onStopTrackingTouch(seekBar: SeekBar?) {
                    isUserSeeking = false
                    val targetPosition = seekBar?.progress?.toLong() ?: 0L
                    medxVideoPlayer.seekTo(targetPosition)
                }
            }
        )

        ivPlay.setOnClickListener {
            val exoPlayer = medxVideoPlayer.exoPlayer
            when {
                exoPlayer.isPlaying -> exoPlayer.pause()
                exoPlayer.playbackState == Player.STATE_ENDED -> {
                    exoPlayer.seekTo(0L)
                    exoPlayer.play()
                }
                else -> exoPlayer.play()
            }
            updatePlayPauseIcon()
        }

        ivStop.setOnClickListener {
            medxVideoPlayer.exoPlayer.pause()
            medxVideoPlayer.seekTo(0L)
            seekBar.progress = 0
            tvPosition.text = MedxPlayerUtilities.formatDuration(0L)
            updatePlayPauseIcon()
        }

        ivPrevious.setOnClickListener {
            val exoPlayer = medxVideoPlayer.exoPlayer
            if (exoPlayer.currentPosition > 3_000L) {
                medxVideoPlayer.seekTo(0L)
            } else if (exoPlayer.hasPreviousMediaItem()) {
                exoPlayer.seekToPreviousMediaItem()
            } else {
                medxVideoPlayer.seekTo(0L)
            }
        }

        ivNext.setOnClickListener {
            val exoPlayer = medxVideoPlayer.exoPlayer
            if (exoPlayer.hasNextMediaItem()) {
                exoPlayer.seekToNextMediaItem()
            }
        }

        ivQuality.setOnClickListener {
            showQualitySelectionDialog()
        }

        medxVideoPlayer.addMediaItems(
            listOf(
                MediaItem.Builder()
                    .setUri("https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8".toUri())
                    .setMediaMetadata(
                        MediaMetadata.Builder().setTitle("Tears of Steel (HLS)")
                            .setMediaType(MediaMetadata.MEDIA_TYPE_VIDEO)
                            .build()
                    )
                    .build(),
                MediaItem.Builder()
                    .setUri("https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8".toUri())
                    .setMediaMetadata(
                        MediaMetadata.Builder().setTitle("Tears of Steel (HLS)")
                            .setMediaType(MediaMetadata.MEDIA_TYPE_VIDEO)
                            .build()
                    )
                    .build(),
                MediaItem.Builder()
                    .setUri("http://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4".toUri())
                    .setMediaMetadata(
                        MediaMetadata.Builder().setTitle("Big Buck Bunny (MP4)")
                            .setMediaType(MediaMetadata.MEDIA_TYPE_VIDEO)
                            .build()
                    )
                    .build()
            )
        )

        medxVideoPlayer.prepare()
        updatePlayPauseIcon()
        updateSelectedQualityLabel(medxVideoPlayer.getSelectedVideoQuality())
        handler.post(progressRunnable)
    }

    private fun showQualitySelectionDialog() {
        val qualityLabels = mutableListOf("Auto")
        qualityLabels.addAll(availableQualities.map { it.toDisplayLabel() })
        val selectedQuality = medxVideoPlayer.getSelectedVideoQuality()
        val checkedItem = if (selectedQuality == null) {
            0
        } else {
            availableQualities.indexOfFirst { it == selectedQuality }.let { index ->
                if (index < 0) 0 else index + 1
            }
        }

        AlertDialog.Builder(this)
            .setTitle("Select Video Quality")
            .setSingleChoiceItems(qualityLabels.toTypedArray(), checkedItem) { dialog, selectedIndex ->
                if (selectedIndex == 0) {
                    medxVideoPlayer.clearVideoQualityOverride()
                } else {
                    medxVideoPlayer.selectVideoQuality(availableQualities[selectedIndex - 1])
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun updateSelectedQualityLabel(selectedQuality: VideoQuality?) {
        tvCurrentQuality.text = if (selectedQuality == null) {
            "Quality: Auto"
        } else {
            "Quality: ${selectedQuality.toDisplayLabel()}"
        }
    }

    private fun updatePlayPauseIcon() {
        val iconRes = if (medxVideoPlayer.exoPlayer.isPlaying) {
            R.drawable.baseline_pause_24
        } else {
            R.drawable.baseline_play_arrow_24
        }
        ivPlay.setImageDrawable(ContextCompat.getDrawable(this, iconRes))
    }

    private fun updatePlayerTime() {
        val position = medxVideoPlayer.exoPlayer.currentPosition
        val duration = medxVideoPlayer.exoPlayer.duration

        tvPosition.text = MedxPlayerUtilities.formatDuration(position)
        if (duration > 0L) {
            tvDuration.text = MedxPlayerUtilities.formatDuration(duration)
            if (!isUserSeeking) {
                seekBar.max = duration.toInt()
                seekBar.progress = position.toInt()
            }
        }
    }

    override fun onPause() {
        super.onPause()
        medxVideoPlayer.exoPlayer.pause()
        handler.removeCallbacks(progressRunnable)
    }

    override fun onResume() {
        super.onResume()
        handler.post(progressRunnable)
    }

    override fun onStop() {
        super.onStop()
        handler.removeCallbacks(progressRunnable)
    }

    override fun onDestroy() {
        handler.removeCallbacks(progressRunnable)
        medxVideoPlayer.exoPlayer.release()
        super.onDestroy()
    }
}