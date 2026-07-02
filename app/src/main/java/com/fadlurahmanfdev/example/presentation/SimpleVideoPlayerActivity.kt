package com.fadlurahmanfdev.example.presentation

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView
import com.fadlurahmanfdev.example.R
import com.fadlurahmanfdev.medx_player.MedxPlayer
import com.fadlurahmanfdev.medx_player.api.MedxVideoPlayer

class SimpleVideoPlayerActivity : AppCompatActivity() {
    lateinit var medxVideoPlayer: MedxVideoPlayer
    lateinit var playerView: PlayerView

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

        medxVideoPlayer = MedxVideoPlayer(this)
        medxVideoPlayer.initialize(playWhenReady = true)
        playerView.player = medxVideoPlayer.exoPlayer

        medxVideoPlayer.addMediaItems(
            listOf(
                MediaItem.Builder()
                    .setUri("https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8".toUri())
                    .setMediaMetadata(
                        MediaMetadata.Builder().setTitle("Big Buck Bunny")
                            .setMediaType(MediaMetadata.MEDIA_TYPE_VIDEO)
                            .build()
                    )
                    .build()
            )
        )

        medxVideoPlayer.prepare()
    }

    override fun onPause() {
        super.onPause()
    }

    override fun onStop() {
        super.onStop()
    }

    override fun onDestroy() {
        super.onDestroy()
    }
}