package com.example.cineverse.player

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.OnBackPressedCallback
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
            play()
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

    override fun onResume() {
        super.onResume()
        exoPlayer?.play()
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
    val context = androidx.compose.ui.platform.LocalContext.current
    var playbackSpeed by remember { mutableStateOf(1.0f) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var currentQuality by remember { mutableStateOf("1080p HD (Adaptive)") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    this.player = player
                    useController = true
                    keepScreenOn = true
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Top Control Bar with Back and Settings buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onBackClick,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE50914)), // Streaming Red
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("← Back", color = Color.White, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = { showSettingsDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF141925).copy(alpha = 0.85f)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("⚙️ $currentQuality (${playbackSpeed}x)", color = Color(0xFF65CFFF), fontWeight = FontWeight.Bold)
            }
        }

        if (showSettingsDialog) {
            AlertDialog(
                onDismissRequest = { showSettingsDialog = false },
                containerColor = Color(0xFF141925),
                title = { Text("Stream Settings", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Playback Speed", color = Color(0xFF65CFFF), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        val speeds = listOf(0.5f, 1.0f, 1.25f, 1.5f, 2.0f)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            speeds.forEach { speed ->
                                Button(
                                    onClick = {
                                        playbackSpeed = speed
                                        player.setPlaybackSpeed(speed)
                                        Toast.makeText(context, "Speed set to ${speed}x", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (playbackSpeed == speed) Color(0xFFE5093F) else Color(0xFF1B2230)
                                    ),
                                    shape = RoundedCornerShape(6.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("${speed}x", color = Color.White, fontSize = 13.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Video Quality Profile", color = Color(0xFF65CFFF), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        val qualities = listOf("1080p Full HD (Adaptive)", "720p HD", "480p SD")
                        qualities.forEach { q ->
                            OutlinedButton(
                                onClick = {
                                    currentQuality = q
                                    showSettingsDialog = false
                                    Toast.makeText(context, "Quality switched to $q", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = if (currentQuality == q) Color(0xFF65CFFF) else Color.White),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(q)
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showSettingsDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A8E1)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Close", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    }
}
