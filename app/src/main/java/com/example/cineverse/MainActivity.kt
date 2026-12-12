package com.example.cineverse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.cineverse.data.model.Movie
import com.example.cineverse.data.model.TvShow
import com.example.cineverse.data.repository.MovieRepository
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
                    color = Color(0xFF080A10) // Cineverse Background
                ) {
                    CineverseApp(
                        onPlayClick = {
                            startActivity(PlayerActivity.createIntent(this))
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CineverseApp(onPlayClick: () -> Unit) {
    val repository = remember { MovieRepository() }
    var selectedTab by remember { mutableStateOf("Home") }
    var trendingMovies by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var popularMovies by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var popularTvShows by remember { mutableStateOf<List<TvShow>>(emptyList()) }
    var airingTodayTv by remember { mutableStateOf<List<TvShow>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var selectedMovie by remember { mutableStateOf<Movie?>(null) }
    var watchlist by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    fun loadSampleDemoData() {
        trendingMovies = listOf(
            Movie(1, "The Dark Knight", "Action thriller masterpiece featuring Batman.", null, null, 9.0, "2008-07-18"),
            Movie(2, "Inception", "A thief who steals corporate secrets through dream-sharing technology.", null, null, 8.8, "2010-07-16"),
            Movie(3, "Interstellar", "A team of explorers travel through a wormhole in space.", null, null, 8.7, "2014-11-07")
        )
        popularMovies = trendingMovies
        popularTvShows = listOf(
            TvShow(1, "Breaking Bad", "A chemistry teacher diagnosed with inoperable lung cancer.", null, null, 9.5, "2008-01-20"),
            TvShow(2, "Stranger Things", "When a young boy vanishes, a small town uncovers a mystery.", null, null, 8.7, "2016-07-15")
        )
        airingTodayTv = popularTvShows
    }

    LaunchedEffect(Unit) {
        try {
            val success = withTimeoutOrNull(4000L) {
                trendingMovies = repository.getTrendingMovies().results
                popularMovies = repository.getPopularMovies().results
                popularTvShows = repository.getPopularTvShows().results
                airingTodayTv = repository.getAiringTodayTvShows().results
                true
            } ?: false
            if (!success) throw Exception("Timeout")
        } catch (_: Exception) {
            loadSampleDemoData()
            errorMessage = "Offline Mode: Showing demo content."
        } finally {
            isLoading = false
        }
    }

    // Search effect
    LaunchedEffect(searchQuery) {
        if (searchQuery.isNotBlank()) {
            try {
                val res = repository.searchMovies(searchQuery)
                searchResults = res.results
            } catch (_: Exception) {
                searchResults = trendingMovies.filter { it.title?.contains(searchQuery, ignoreCase = true) == true }
            }
        } else {
            searchResults = emptyList()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF080A10))
    ) {
        // Top Navigation Bar (Amazon Prime Style)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF141925))
                .padding(horizontal = 32.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(28.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CINEVERSE",
                    color = Color(0xFFE5093F),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                val tabs = listOf("Home", "Movies", "TV Shows", "Search", "My List")
                tabs.forEach { tab ->
                    Text(
                        text = tab,
                        color = if (selectedTab == tab) Color(0xFF65CFFF) else Color.White,
                        fontSize = 16.sp,
                        fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.clickable { selectedTab = tab }
                    )
                }
            }

            Button(
                onClick = onPlayClick,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE5093F))
            ) {
                Text("▶ Play Sample", color = Color.White)
            }
        }

        // Tab Content
        Box(modifier = Modifier.fillMaxSize()) {
            when (selectedTab) {
                "Home" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        // Featured Hero Banner
                        val featured = trendingMovies.firstOrNull()
                        if (featured != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(400.dp)
                            ) {
                                val backdropUrl = "https://image.tmdb.org/t/p/original${featured.backdropPath ?: featured.posterPath}"
                                AsyncImage(
                                    model = backdropUrl,
                                    contentDescription = featured.title,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                // Gradient Overlay
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(Color.Transparent, Color(0xFF080A10)),
                                                startY = 200f
                                            )
                                        )
                                )

                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(36.dp)
                                ) {
                                    Text(
                                        text = "NEW SEASON",
                                        color = Color(0xFF65CFFF),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = featured.title ?: "Featured Movie",
                                        color = Color.White,
                                        fontSize = 36.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = featured.overview ?: "Cinematic masterpiece available now on CINEVERSE.",
                                        color = Color(0xFFAAB4C5),
                                        fontSize = 14.sp,
                                        maxLines = 2,
                                        modifier = Modifier.width(600.dp)
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                        Button(
                                            onClick = onPlayClick,
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE5093F))
                                        ) {
                                            Text("▶ Watch Now", color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(
                                            onClick = { selectedMovie = featured },
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                                        ) {
                                            Text("More Details")
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                if (!watchlist.contains(featured)) watchlist = watchlist + featured
                                            },
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF65CFFF))
                                        ) {
                                            Text(if (watchlist.contains(featured)) "✓ In My List" else "+ Add to My List")
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        errorMessage?.let {
                            Text(text = it, color = Color(0xFFFFCC00), fontSize = 14.sp, modifier = Modifier.padding(horizontal = 36.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        if (trendingMovies.isNotEmpty()) {
                            ContentRow(title = "Trending Movies", movies = trendingMovies, onMovieClick = { selectedMovie = it }, onPlayClick)
                        }
                        if (popularMovies.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(24.dp))
                            ContentRow(title = "Popular Movies", movies = popularMovies, onMovieClick = { selectedMovie = it }, onPlayClick)
                        }
                        if (watchlist.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(24.dp))
                            ContentRow(title = "My Watchlist", movies = watchlist, onMovieClick = { selectedMovie = it }, onPlayClick)
                        }
                    }
                }
                "Movies" -> {
                    Column(modifier = Modifier.fillMaxSize().padding(36.dp).verticalScroll(rememberScrollState())) {
                        Text("Movies Catalog", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(24.dp))
                        ContentRow(title = "All Popular Movies", movies = popularMovies, onMovieClick = { selectedMovie = it }, onPlayClick)
                        Spacer(modifier = Modifier.height(24.dp))
                        ContentRow(title = "Trending Today", movies = trendingMovies, onMovieClick = { selectedMovie = it }, onPlayClick)
                    }
                }
                "TV Shows" -> {
                    Column(modifier = Modifier.fillMaxSize().padding(36.dp).verticalScroll(rememberScrollState())) {
                        Text("TV Shows Catalog", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(24.dp))
                        TvContentRow(title = "Popular TV Shows", shows = popularTvShows, onPlayClick)
                        Spacer(modifier = Modifier.height(24.dp))
                        TvContentRow(title = "Airing Today", shows = airingTodayTv, onPlayClick)
                    }
                }
                "Search" -> {
                    Column(modifier = Modifier.fillMaxSize().padding(36.dp)) {
                        Text("Search Movies & TV Shows", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("Search title...") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF65CFFF),
                                unfocusedBorderColor = Color.Gray,
                                focusedLabelColor = Color(0xFF65CFFF)
                            )
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        if (searchResults.isNotEmpty()) {
                            ContentRow(title = "Search Results", movies = searchResults, onMovieClick = { selectedMovie = it }, onPlayClick)
                        } else if (searchQuery.isNotBlank()) {
                            Text("No results found for '$searchQuery'", color = Color.LightGray)
                        } else {
                            Text("Type a movie title to search...", color = Color.Gray)
                        }
                    }
                }
                "My List" -> {
                    Column(modifier = Modifier.fillMaxSize().padding(36.dp).verticalScroll(rememberScrollState())) {
                        Text("My Watchlist", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(24.dp))
                        if (watchlist.isNotEmpty()) {
                            ContentRow(title = "Saved Items", movies = watchlist, onMovieClick = { selectedMovie = it }, onPlayClick)
                        } else {
                            Text("Your watchlist is empty. Add movies from Home or Search!", color = Color.LightGray)
                        }
                    }
                }
            }
        }

        // Details Dialog
        selectedMovie?.let { movie ->
            AlertDialog(
                onDismissRequest = { selectedMovie = null },
                containerColor = Color(0xFF141925),
                title = { Text(movie.title ?: "Details", color = Color.White, fontSize = 22.sp) },
                text = {
                    Column {
                        val backdropUrl = "https://image.tmdb.org/t/p/w500${movie.backdropPath ?: movie.posterPath}"
                        AsyncImage(
                            model = backdropUrl,
                            contentDescription = movie.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "Rating: ⭐ ${movie.voteAverage ?: "N/A"} | Release: ${movie.releaseDate ?: "N/A"}", color = Color(0xFF65CFFF))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = movie.overview ?: "No synopsis available.", color = Color(0xFFAAB4C5), fontSize = 14.sp)
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            selectedMovie = null
                            onPlayClick()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE5093F))
                    ) {
                        Text("▶ Play Video", color = Color.White)
                    }
                },
                dismissButton = {
                    OutlinedButton(onClick = { selectedMovie = null }) {
                        Text("Close", color = Color.White)
                    }
                }
            )
        }
    }
}

@Composable
fun ContentRow(
    title: String,
    movies: List<Movie>,
    onMovieClick: (Movie) -> Unit,
    onPlayClick: () -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 36.dp)) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(movies) { movie ->
                Card(
                    modifier = Modifier
                        .width(160.dp)
                        .height(240.dp)
                        .clickable { onMovieClick(movie) },
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2230)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        val imageUrl = "https://image.tmdb.org/t/p/w500${movie.posterPath}"
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = movie.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = movie.title ?: "Unknown",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TvContentRow(
    title: String,
    shows: List<TvShow>,
    onPlayClick: () -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 36.dp)) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(shows) { show ->
                Card(
                    modifier = Modifier
                        .width(160.dp)
                        .height(240.dp)
                        .clickable { onPlayClick() },
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2230)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        val imageUrl = "https://image.tmdb.org/t/p/w500${show.posterPath}"
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = show.name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = show.name ?: "Unknown",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
