package com.example.cineverse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
                    color = Color(0xFF080A10) // Cineverse Background
                ) {
                    CineverseMobileApp(
                        onPlayClick = {
                            startActivity(PlayerActivity.createIntent(this))
                        }
                    )
                }
            }
        }
    }
}

data class MobileDataBundle(
    val trending: MovieResponse,
    val popular: MovieResponse,
    val popularTv: TvShowResponse,
    val airingTv: TvShowResponse
)

@Composable
fun CineverseMobileApp(onPlayClick: () -> Unit) {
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
            val result = withTimeoutOrNull(4000L) {
                repository.safeApiCall {
                    MobileDataBundle(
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
                else -> {
                    loadSampleDemoData()
                    errorMessage = "Offline Mode: Showing demo content."
                }
            }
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

    Scaffold(
        containerColor = Color(0xFF080A10),
        bottomBar = {
            // Modern Mobile Bottom Navigation Bar
            NavigationBar(
                containerColor = Color(0xFF141925),
                tonalElevation = 8.dp
            ) {
                val tabs = listOf("Home", "Movies", "TV Shows", "Search", "My List")
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = {
                            // Simple text icon representation for mobile tabs
                            Text(
                                text = when (tab) {
                                    "Home" -> "🏠"
                                    "Movies" -> "🎬"
                                    "TV Shows" -> "📺"
                                    "Search" -> "🔍"
                                    else -> "⭐"
                                },
                                fontSize = 18.sp
                            )
                        },
                        label = { Text(tab, color = if (selectedTab == tab) Color(0xFF65CFFF) else Color.LightGray) },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = Color(0xFFE5093F).copy(alpha = 0.3f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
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
                                    .height(380.dp)
                            ) {
                                val backdropUrl = "https://image.tmdb.org/t/p/original${featured.backdropPath ?: featured.posterPath}"
                                AsyncImage(
                                    model = backdropUrl,
                                    contentDescription = featured.title,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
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
                                        .padding(20.dp)
                                ) {
                                    Text(
                                        text = "FEATURED TODAY",
                                        color = Color(0xFF65CFFF),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = featured.title ?: "Movie Title",
                                        color = Color.White,
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Button(
                                            onClick = onPlayClick,
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE5093F))
                                        ) {
                                            Text("▶ Play", color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(
                                            onClick = { selectedMovie = featured },
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                                        ) {
                                            Text("Details")
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                if (!watchlist.contains(featured)) watchlist = watchlist + featured
                                            },
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF65CFFF))
                                        ) {
                                            Text(if (watchlist.contains(featured)) "✓ Saved" else "+ My List")
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        errorMessage?.let {
                            Text(text = it, color = Color(0xFFFFCC00), fontSize = 13.sp, modifier = Modifier.padding(horizontal = 16.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        if (trendingMovies.isNotEmpty()) {
                            ContentRow(title = "Trending Movies", movies = trendingMovies, onMovieClick = { selectedMovie = it })
                        }
                        if (popularMovies.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(20.dp))
                            ContentRow(title = "Popular Movies", movies = popularMovies, onMovieClick = { selectedMovie = it })
                        }
                        if (popularTvShows.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(20.dp))
                            TvContentRow(title = "Popular TV Shows", shows = popularTvShows)
                        }
                        Spacer(modifier = Modifier.height(32.dp))
                    }
                }
                "Movies" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Text("Explore Movies", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(16.dp))
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(popularMovies) { movie ->
                                MovieGridItem(movie = movie, onClick = { selectedMovie = movie })
                            }
                        }
                    }
                }
                "TV Shows" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Text("Explore TV Shows", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(16.dp))
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(popularTvShows) { show ->
                                TvGridItem(show = show)
                            }
                        }
                    }
                }
                "Search" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Text("Search Catalog", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("Search movies...") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF65CFFF),
                                unfocusedBorderColor = Color.Gray,
                                focusedLabelColor = Color(0xFF65CFFF)
                            )
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        if (searchResults.isNotEmpty()) {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(searchResults) { movie ->
                                    MovieGridItem(movie = movie, onClick = { selectedMovie = movie })
                                }
                            }
                        } else if (searchQuery.isNotBlank()) {
                            Text("No results found.", color = Color.LightGray)
                        } else {
                            Text("Type a movie title to begin search...", color = Color.Gray)
                        }
                    }
                }
                "My List" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Text("My Watchlist", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(16.dp))
                        if (watchlist.isNotEmpty()) {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(watchlist) { movie ->
                                    MovieGridItem(movie = movie, onClick = { selectedMovie = movie })
                                }
                            }
                        } else {
                            Text("Your watchlist is empty.", color = Color.LightGray)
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
                title = { Text(movie.title ?: "Details", color = Color.White, fontSize = 20.sp) },
                text = {
                    Column {
                        val backdropUrl = "https://image.tmdb.org/t/p/w500${movie.backdropPath ?: movie.posterPath}"
                        AsyncImage(
                            model = backdropUrl,
                            contentDescription = movie.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = "Rating: ⭐ ${movie.voteAverage ?: "N/A"} | Release: ${movie.releaseDate ?: "N/A"}", color = Color(0xFF65CFFF), fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = movie.overview ?: "No synopsis available.", color = Color(0xFFAAB4C5), fontSize = 13.sp, maxLines = 4)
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
    onMovieClick: (Movie) -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(movies) { movie ->
                Card(
                    modifier = Modifier
                        .width(130.dp)
                        .height(190.dp)
                        .clickable { onMovieClick(movie) },
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2230)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        val imageUrl = "https://image.tmdb.org/t/p/w500${movie.posterPath}"
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = movie.title,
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
                                text = movie.title ?: "Unknown",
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

@Composable
fun TvContentRow(
    title: String,
    shows: List<TvShow>
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(shows) { show ->
                Card(
                    modifier = Modifier
                        .width(130.dp)
                        .height(190.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2230)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        val imageUrl = "https://image.tmdb.org/t/p/w500${show.posterPath}"
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = show.name,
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
                                text = show.name ?: "Unknown",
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

@Composable
fun MovieGridItem(movie: Movie, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .height(210.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2230)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            val imageUrl = "https://image.tmdb.org/t/p/w500${movie.posterPath}"
            AsyncImage(
                model = imageUrl,
                contentDescription = movie.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(165.dp),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = movie.title ?: "Unknown",
                    color = Color.White,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun TvGridItem(show: TvShow) {
    Card(
        modifier = Modifier.height(210.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2230)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            val imageUrl = "https://image.tmdb.org/t/p/w500${show.posterPath}"
            AsyncImage(
                model = imageUrl,
                contentDescription = show.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(165.dp),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = show.name ?: "Unknown",
                    color = Color.White,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }
        }
    }
}
