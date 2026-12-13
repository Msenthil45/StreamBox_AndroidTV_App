package com.example.cineverse.player

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.OnBackPressedCallback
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
import com.example.cineverse.data.local.LocalDatabaseManager
import com.example.cineverse.data.local.ViewingHistoryItem
import com.example.cineverse.ui.theme.CINEVERSETheme

class PlayerActivity : ComponentActivity() {

    private var exoPlayer: ExoPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val videoUrl = intent.getStringExtra(EXTRA_VIDEO_URL) ?: DEFAULT_VIDEO_URL
        val startPosition = intent.getLongExtra(EXTRA_START_POSITION, 0L)

        exoPlayer = ExoPlayer.Builder(this).build().apply {
            setMediaItem(MediaItem.fromUri(videoUrl))
            prepare()
            if (startPosition > 0) {
                seekTo(startPosition)
            }
            playWhenReady = true
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                saveProgress()
                finish()
            }
        })

        setContent {
            CINEVERSETheme {
                PlayerScreen(
                    player = exoPlayer!!,
                    onBackClick = {
                        saveProgress()
                        finish()
                    }
                )
            }
        }
    }

    private fun saveProgress() {
        exoPlayer?.let { player ->
            val dbManager = LocalDatabaseManager(this)
            val profileId = dbManager.getActiveProfileId()
            val tmdbId = intent.getIntExtra(EXTRA_TMDB_ID, 1)
            val title = intent.getStringExtra(EXTRA_TITLE) ?: "Sample Video"
            val posterPath = intent.getStringExtra(EXTRA_POSTER_PATH)
            dbManager.saveHistory(
                ViewingHistoryItem(
                    profileId = profileId,
                    tmdbId = tmdbId,
                    title = title,
                    posterPath = posterPath,
                    progressMs = player.currentPosition,
                    durationMs = player.duration.coerceAtLeast(1L)
                )
            )
        }
    }

    override fun onPause() {
        super.onPause()
        saveProgress()
        exoPlayer?.pause()
    }

    override fun onDestroy() {
        super.onDestroy()
        exoPlayer?.release()
        exoPlayer = null
    }

    companion object {
        const val EXTRA_VIDEO_URL = "extra_video_url"
        const val EXTRA_TMDB_ID = "extra_tmdb_id"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_POSTER_PATH = "extra_poster_path"
        const val EXTRA_START_POSITION = "extra_start_position"
        const val DEFAULT_VIDEO_URL = "https://samplelib.com/mp4/sample-30s.mp4"

        fun createIntent(
            context: Context,
            url: String = DEFAULT_VIDEO_URL,
            tmdbId: Int = 1,
            title: String = "Sample Video",
            posterPath: String? = null,
            startPositionMs: Long = 0L
        ): Intent {
            return Intent(context, PlayerActivity::class.java).apply {
                putExtra(EXTRA_VIDEO_URL, url)
                putExtra(EXTRA_TMDB_ID, tmdbId)
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_POSTER_PATH, posterPath)
                putExtra(EXTRA_START_POSITION, startPositionMs)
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
