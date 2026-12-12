package com.example.cineverse.player

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.cineverse.ui.theme.CINEVERSETheme

class PlayerActivity : ComponentActivity() {

    private var exoPlayer: ExoPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val videoUrl = intent.getStringExtra(EXTRA_VIDEO_URL) ?: DEFAULT_VIDEO_URL

        exoPlayer = ExoPlayer.Builder(this).build().apply {
            setMediaItem(MediaItem.fromUri(videoUrl))
            prepare()
            playWhenReady = true
        }

        setContent {
            CINEVERSETheme {
                PlayerScreen(
                    player = exoPlayer!!,
                    onBackClick = { finish() }
                )
            }
        }
    }

    override fun onPause() {
        super.onPause()
        exoPlayer?.pause()
    }

    override fun onDestroy() {
        super.onDestroy()
        exoPlayer?.release()
        exoPlayer = null
    }

    companion object {
        const val EXTRA_VIDEO_URL = "extra_video_url"
        const val DEFAULT_VIDEO_URL = "https://samplelib.com/mp4/sample-30s.mp4"

        fun createIntent(context: Context, url: String = DEFAULT_VIDEO_URL): Intent {
            return Intent(context, PlayerActivity::class.java).apply {
                putExtra(EXTRA_VIDEO_URL, url)
            }
        }
    }
}

@Composable
fun PlayerScreen(player: ExoPlayer, onBackClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        AndroidView(
            factory = { context ->
                PlayerView(context).apply {
                    this.player = player
                    useController = true
                    keepScreenOn = true
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        Button(
            onClick = onBackClick,
            modifier = Modifier
                .padding(24.dp)
                .align(Alignment.TopStart),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE50914)) // Streaming Red
        ) {
            Text("← Back", color = Color.White)
        }
    }
}
