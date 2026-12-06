package com.example.cineverse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.cineverse.data.model.Movie
import com.example.cineverse.data.model.MovieResponse
import com.example.cineverse.data.model.TvShow
import com.example.cineverse.data.model.TvShowResponse
import com.example.cineverse.data.repository.MovieRepository
import com.example.cineverse.data.util.Result
import com.example.cineverse.player.PlayerActivity
import com.example.cineverse.ui.theme.CINEVERSETheme
import kotlinx.coroutines.withTimeoutOrNull

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            CINEVERSETheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF121212) // Enforce Dark Mode
                ) {
                    HomeScreen(
                        onPlayClick = {
                            startActivity(PlayerActivity.createIntent(this))
                        }
                    )
                }
            }
        }
    }
}

data class DataBundle(
    val trending: MovieResponse,
    val popular: MovieResponse,
    val popularTv: TvShowResponse,
    val airingTv: TvShowResponse
)

@Composable
fun HomeScreen(onPlayClick: () -> Unit) {
    val repository = remember { MovieRepository() }
    var trendingMovies by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var popularMovies by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var popularTvShows by remember { mutableStateOf<List<TvShow>>(emptyList()) }
    var airingTodayTv by remember { mutableStateOf<List<TvShow>>(emptyList()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    fun loadSampleDemoData() {
        trendingMovies = listOf(
            Movie(1, "The Dark Knight", "Action thriller masterpiece", null, null, 9.0, "2008-07-18"),
            Movie(2, "Inception", "Sci-Fi dream heist", null, null, 8.8, "2010-07-16"),
            Movie(3, "Interstellar", "Space exploration epic", null, null, 8.7, "2014-11-07")
        )
        popularMovies = trendingMovies
        popularTvShows = listOf(
            TvShow(1, "Breaking Bad", "Chemistry teacher turns kingpin", null, null, 9.5, "2008-01-20"),
            TvShow(2, "Stranger Things", "Sci-Fi mystery adventure", null, null, 8.7, "2016-07-15")
        )
        airingTodayTv = popularTvShows
    }

    LaunchedEffect(Unit) {
        try {
            if (BuildConfig.TMDB_API_KEY.isBlank()) {
                errorMessage = "TMDB API key is missing. Check local.properties."
                loadSampleDemoData()
            } else {
                val result = withTimeoutOrNull(4000L) {
                    repository.safeApiCall {
                        DataBundle(
                            trending = repository.getTrendingMovies(),
                            popular = repository.getPopularMovies(),
                            popularTv = repository.getPopularTvShows(),
                            airingTv = repository.getAiringTodayTvShows()
                        )
                    }
                }

                when (result) {
                    is Result.Success -> {
                        val data = result.data
                        trendingMovies = data.trending.results
                        popularMovies = data.popular.results
                        popularTvShows = data.popularTv.results
                        airingTodayTv = data.airingTv.results
                    }
                    is Result.Error -> {
                        errorMessage = "${result.message} Showing sample demo content."
                        loadSampleDemoData()
                    }
                    Result.Loading -> {
                        // Loading state
                    }
                    null -> {
                        errorMessage = "Network timeout (offline mode). Showing sample demo content."
                        loadSampleDemoData()
                    }
                }
            }
        } catch (e: Exception) {
            errorMessage = "Error: ${e.localizedMessage}. Showing sample demo content."
            loadSampleDemoData()
        } finally {
            isLoading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        // App Header & Default Player Test Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "CINEVERSE (StreamBox TV)",
                color = Color.White,
                fontSize = 24.sp
            )
            Button(
                onClick = onPlayClick,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
            ) {
                Text("Play Sample Video", color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color.Red)
            }
        }

        errorMessage?.let { error ->
            Text(text = error, color = Color.Yellow, fontSize = 14.sp, modifier = Modifier.padding(bottom = 8.dp))
        }

        if (trendingMovies.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            ContentRow(
                title = "Trending Movies",
                items = trendingMovies.map { it.title to it.posterPath },
                onPlayClick
            )
        }

        if (popularMovies.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            ContentRow(
                title = "Popular Movies",
                items = popularMovies.map { it.title to it.posterPath },
                onPlayClick
            )
        }

        if (popularTvShows.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            ContentRow(
                title = "Popular TV Shows",
                items = popularTvShows.map { it.name to it.posterPath },
                onPlayClick
            )
        }

        if (airingTodayTv.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            ContentRow(
                title = "Airing Today TV Shows",
                items = airingTodayTv.map { it.name to it.posterPath },
                onPlayClick
            )
        }
    }
}

@Composable
fun ContentRow(
    title: String,
    items: List<Pair<String?, String?>>,
    onPlayClick: () -> Unit
) {
    Column {
        Text(
            text = title,
            color = Color.White,
            fontSize = 18.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items) { (name, posterPath) ->
                Card(
                    modifier = Modifier
                        .width(130.dp)
                        .height(190.dp)
                        .clickable { onPlayClick() },
                    colors = CardDefaults.cardColors(containerColor = Color.DarkGray)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        val imageUrl = "https://image.tmdb.org/t/p/w500$posterPath"
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = name ?: "Unknown",
                                color = Color.White,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
