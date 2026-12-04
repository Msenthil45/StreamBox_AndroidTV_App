package com.example.cineverse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.cineverse.data.repository.MovieRepository
import com.example.cineverse.ui.theme.CINEVERSETheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            CINEVERSETheme {
                Scaffold { innerPadding ->
                    TmdbTestScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun TmdbTestScreen(modifier: Modifier = Modifier) {
    val repository = remember { MovieRepository() }
    var message by remember { mutableStateOf("Loading movies...") }
    var movieTitles by remember { mutableStateOf<List<String>>(emptyList()) }

    LaunchedEffect(Unit) {
        try {
            if (BuildConfig.TMDB_API_KEY.isBlank()) {
                message = "TMDB API key is missing. Check local.properties."
            } else {
                val response = repository.getTrendingMovies()

                movieTitles = response.results.mapNotNull { it.title }
                message = "TMDB API connected successfully!"
            }
        } catch (e: Exception) {
            message = "API Error: ${e.message}"
        }
    }

    Column(modifier = modifier) {
        Text(text = "CINEVERSE - TMDB API Test")
        Text(text = message)

        if (message == "Loading movies...") {
            CircularProgressIndicator()
        }

        movieTitles.forEach { title ->
            Text(text = title)
        }
    }
}
