package com.fadlurahmanfdev.example.presentation

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.RecyclerView
import com.fadlurahmanfdev.example.R
import com.fadlurahmanfdev.example.data.dto.model.FeatureModel

class SelectionFeatureActivity : AppCompatActivity(), ListExampleAdapter.Callback {
    private lateinit var adapter: ListExampleAdapter

    private val features = listOf(
        FeatureModel(
            featureIcon = R.drawable.baseline_play_arrow_24,
            enum = "SIMPLE_AUDIO_PLAYER",
            title = "Simple Audio Player",
            desc = "Audio playback without foreground service."
        ),
        FeatureModel(
            featureIcon = R.drawable.baseline_play_arrow_24,
            enum = "AUDIO_PLAYER_FILE",
            title = "Audio Player From File",
            desc = "Pick local audio files before playback."
        ),
        FeatureModel(
            featureIcon = R.drawable.baseline_play_arrow_24,
            enum = "FOREGROUND_AUDIO_PLAYER",
            title = "Foreground Service Audio Player",
            desc = "Playback with foreground notification support."
        ),
        FeatureModel(
            featureIcon = R.drawable.baseline_play_arrow_24,
            enum = "SIMPLE_VIDEO_PLAYER",
            title = "Simple Video Player",
            desc = "Basic network video playback example."
        ),
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val recyclerView = findViewById<RecyclerView>(R.id.rv)
        adapter = ListExampleAdapter().apply {
            setCallback(this@SelectionFeatureActivity)
            setList(features)
            setHasStableIds(true)
        }

        recyclerView.setHasFixedSize(true)
        recyclerView.setItemViewCacheSize(features.size)
        recyclerView.adapter = adapter
    }

    override fun onClicked(item: FeatureModel) {
        val activityClass = when (item.enum) {
            "SIMPLE_AUDIO_PLAYER" -> SimpleAudioPlayerActivity::class.java
            "AUDIO_PLAYER_FILE" -> SimpleAudioPlayerForAudioFileActivity::class.java
            "FOREGROUND_AUDIO_PLAYER" -> ForegroundServiceAudioPlayerActivityV2::class.java
            "SIMPLE_VIDEO_PLAYER" -> SimpleVideoPlayerActivity::class.java
            else -> null
        } ?: return

        startActivity(Intent(this, activityClass))
    }
}
