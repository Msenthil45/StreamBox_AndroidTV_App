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
import com.example.cineverse.data.local.LocalDatabaseManager
import com.example.cineverse.data.local.ViewingHistoryItem
import com.example.cineverse.data.local.WatchlistItem
import com.example.cineverse.data.model.CastMember
import com.example.cineverse.data.model.Movie
import com.example.cineverse.data.model.MovieResponse
import com.example.cineverse.data.model.TvShow
import com.example.cineverse.data.model.TvShowResponse
import com.example.cineverse.data.repository.MovieRepository
import com.example.cineverse.data.util.Result
import com.example.cineverse.data.util.UserSessionManager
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
                    color = Color(0xFF0F171E) // Amazon Prime Mobile Dark Blue Background
                ) {
                    CineversePrimeApp(
                        onPlayClick = { movieId, title, poster ->
                            startActivity(PlayerActivity.createIntent(this, tmdbId = movieId, title = title, posterPath = poster))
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
    val topRated: MovieResponse,
    val upcoming: MovieResponse,
    val popularTv: TvShowResponse,
    val airingTv: TvShowResponse
)

@Composable
fun CineversePrimeApp(onPlayClick: (Int, String, String?) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val dbManager = remember { LocalDatabaseManager(context) }
    val sessionManager = remember { UserSessionManager(context) }
    val activeProfileId = remember { dbManager.getActiveProfileId() }

    val repository = remember { MovieRepository() }
    var selectedTab by remember { mutableStateOf("Home") }
    var trendingMovies by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var popularMovies by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var topRatedMovies by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var upcomingMovies by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var popularTvShows by remember { mutableStateOf<List<TvShow>>(emptyList()) }
    var airingTodayTv by remember { mutableStateOf<List<TvShow>>(emptyList()) }
    var languageMovies by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var viewingHistory by remember { mutableStateOf<List<ViewingHistoryItem>>(dbManager.getHistory(activeProfileId)) }

    var userLang by remember { mutableStateOf(sessionManager.preferredLanguage) }
    var userLangName by remember { mutableStateOf(sessionManager.preferredLanguageName) }
    var showLanguageDialog by remember { mutableStateOf(false) }

    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var selectedMovie by remember { mutableStateOf<Movie?>(null) }
    var selectedMovieCast by remember { mutableStateOf<List<CastMember>>(emptyList()) }
    var watchlist by remember { mutableStateOf<List<WatchlistItem>>(dbManager.getWatchlist(activeProfileId)) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    // Genre filter for Movies catalog
    var selectedGenre by remember { mutableStateOf("All") }
    val genres = listOf("All", "Action", "Comedy", "Drama", "Sci-Fi", "Thriller")

    fun loadSampleDemoData() {
        trendingMovies = listOf(
            Movie(1, "The Rings of Power", "Epic fantasy series set in Middle-earth.", null, null, 8.9, "2024-09-01"),
            Movie(2, "Road House", "Ex-UFC fighter takes a job as a bouncer at a rough-and-tumble roadhouse.", null, null, 7.8, "2024-03-21"),
            Movie(3, "The Idea of You", "A 40-year-old single mom begins an unexpected romance with a 24-year-old boyband singer.", null, null, 8.1, "2024-05-02")
        )
        popularMovies = trendingMovies
        topRatedMovies = trendingMovies
        upcomingMovies = trendingMovies
        popularTvShows = listOf(
            TvShow(1, "The Boys", "A fun and irreverent take on what happens when superheroes abuse their superpowers.", null, null, 9.2, "2019-07-26"),
            TvShow(2, "Fallout", "In a future, post-apocalyptic Los Angeles brought about by nuclear decimation.", null, null, 8.6, "2024-04-10")
        )
        airingTodayTv = popularTvShows
        languageMovies = trendingMovies
    }

    LaunchedEffect(userLang) {
        try {
            val result = withTimeoutOrNull(5000L) {
                repository.safeApiCall {
                    MobileDataBundle(
                        trending = repository.getTrendingMovies(),
                        popular = repository.getPopularMovies(),
                        topRated = repository.getTopRatedMovies(),
                        upcoming = repository.getUpcomingMovies(),
                        popularTv = repository.getPopularTvShows(),
                        airingTv = repository.getAiringTodayTvShows()
                    )
                }
            }
            val langResult = withTimeoutOrNull(4000L) {
                repository.discoverMoviesByLanguage(userLang)
            }

            when (result) {
                is Result.Success -> {
                    val data = result.data
                    trendingMovies = data.trending.results
                    popularMovies = data.popular.results
                    topRatedMovies = data.topRated.results
                    upcomingMovies = data.upcoming.results
                    popularTvShows = data.popularTv.results
                    airingTodayTv = data.airingTv.results
                }
                else -> {
                    loadSampleDemoData()
                    errorMessage = "Offline Mode: Showing Prime demo content."
                }
            }

            if (langResult != null && langResult.results.isNotEmpty()) {
                languageMovies = langResult.results
            } else {
                languageMovies = trendingMovies
            }
        } catch (_: Exception) {
            loadSampleDemoData()
            errorMessage = "Offline Mode: Showing Prime demo content."
        } finally {
            isLoading = false
        }
    }

    // Fetch cast members when movie is selected
    LaunchedEffect(selectedMovie) {
        if (selectedMovie != null) {
            try {
                val credits = repository.getMovieCredits(selectedMovie!!.id)
                selectedMovieCast = credits.cast
            } catch (_: Exception) {
                selectedMovieCast = emptyList()
            }
        } else {
            selectedMovieCast = emptyList()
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
        containerColor = Color(0xFF0F171E), // Prime Dark Blue
        topBar = {
            Surface(
                color = Color(0xFF0F171E),
                tonalElevation = 4.dp
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "prime video",
                            color = Color(0xFF00A8E1), // Prime Blue
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedButton(
                            onClick = { showLanguageDialog = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF65CFFF)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                        ) {
                            Text("🌐 $userLangName", fontSize = 12.sp)
                        }
                    }

                    val topNavTabs = listOf("Home", "Movies", "TV Shows", "Sports", "Live TV")
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(topNavTabs) { tab ->
                            val isSelected = selectedTab == tab
                            Text(
                                text = tab,
                                color = if (isSelected) Color.White else Color(0xFFAAB4C5),
                                fontSize = 15.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier
                                    .clickable { selectedTab = tab }
                                    .padding(bottom = 4.dp)
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF0F171E),
                tonalElevation = 8.dp
            ) {
                val bottomTabs = listOf("Home", "Movies", "TV Shows", "Search", "My List")
                bottomTabs.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = {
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
                        label = { Text(tab, color = if (selectedTab == tab) Color(0xFF00A8E1) else Color.LightGray, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = Color(0xFF00A8E1).copy(alpha = 0.2f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (selectedTab) {
                "Home", "Sports", "Live TV" -> {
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
                                    .height(440.dp)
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
                                                colors = listOf(Color.Transparent, Color(0xFF0F171E).copy(alpha = 0.85f), Color(0xFF0F171E)),
                                                startY = 250f
                                            )
                                        )
                                )

                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "prime",
                                        color = Color(0xFF00A8E1),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "NEW SEASON",
                                        color = Color(0xFF00FF88),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = featured.title ?: "The Rings of Power",
                                        color = Color.White,
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))

                                    Button(
                                        onClick = { onPlayClick(featured.id, featured.title ?: "Movie", featured.posterPath) },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFFFFF)),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("▶ Play S2 E1", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { selectedMovie = featured },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text("Details")
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                if (watchlist.none { it.tmdbId == featured.id }) {
                                                    val item = WatchlistItem(activeProfileId, featured.id, featured.title ?: "", featured.posterPath, "movie")
                                                    dbManager.addToWatchlist(item)
                                                    watchlist = dbManager.getWatchlist(activeProfileId)
                                                }
                                            },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF00A8E1)),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(if (watchlist.any { it.tmdbId == featured.id }) "✓ Watchlist" else "+ Watchlist")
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

                        // Continue Watching Row
                        if (viewingHistory.isNotEmpty()) {
                            ContinueWatchingRow(
                                title = "▶ Continue Watching",
                                historyItems = viewingHistory,
                                onItemClick = { item ->
                                    val intent = PlayerActivity.createIntent(
                                        context = context,
                                        tmdbId = item.tmdbId,
                                        title = item.title,
                                        posterPath = item.posterPath,
                                        startPositionMs = item.progressMs
                                    )
                                    context.startActivity(intent)
                                }
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                        }

                        if (languageMovies.isNotEmpty()) {
                            WidescreenContentRow(title = "Prime $userLangName Movies", movies = languageMovies, onMovieClick = { selectedMovie = it })
                            Spacer(modifier = Modifier.height(20.dp))
                        }
                        if (trendingMovies.isNotEmpty()) {
                            WidescreenContentRow(title = "Prime movies", movies = trendingMovies, onMovieClick = { selectedMovie = it })
                        }
                        if (popularMovies.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(20.dp))
                            WidescreenContentRow(title = "Prime Originals", movies = popularMovies, onMovieClick = { selectedMovie = it })
                        }
                        if (topRatedMovies.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(20.dp))
                            WidescreenContentRow(title = "Top Rated Movies", movies = topRatedMovies, onMovieClick = { selectedMovie = it })
                        }
                        if (popularTvShows.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(20.dp))
                            TvWidescreenContentRow(title = "Prime TV Shows", shows = popularTvShows)
                        }
                        Spacer(modifier = Modifier.height(40.dp))
                    }
                }
                "Movies" -> {
                    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        Text("Prime Movies Catalog", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(10.dp))

                        // Genre Filter Chips
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(genres) { genre ->
                                FilterChip(
                                    selected = selectedGenre == genre,
                                    onClick = { selectedGenre = genre },
                                    label = { Text(genre) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(0xFF00A8E1),
                                        selectedLabelColor = Color.White,
                                        containerColor = Color(0xFF1B2230),
                                        labelColor = Color.LightGray
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        val allMovies = (languageMovies + trendingMovies + popularMovies + topRatedMovies).distinctBy { it.id }
                        val filteredMovies = if (selectedGenre == "All") allMovies else allMovies.filter { it.title?.contains(selectedGenre, ignoreCase = true) == true || it.overview?.contains(selectedGenre, ignoreCase = true) == true }

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(1),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(filteredMovies) { movie ->
                                WidescreenGridItem(movie = movie, onClick = { selectedMovie = movie })
                            }
                        }
                    }
                }
                "TV Shows" -> {
                    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        Text("Prime TV Shows Catalog", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(14.dp))
                        val allShows = (popularTvShows + airingTodayTv).distinctBy { it.id }
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(1),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(allShows) { show ->
                                TvWidescreenGridItem(show = show)
                            }
                        }
                    }
                }
                "Search" -> {
                    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        Text("Search Prime", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("Search movies or TV shows...") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        if (searchResults.isNotEmpty()) {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(1),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(searchResults) { movie ->
                                    WidescreenGridItem(movie = movie, onClick = { selectedMovie = movie })
                                }
                            }
                        } else if (searchQuery.isNotBlank()) {
                            Text("No results found.", color = Color.LightGray)
                        } else {
                            Text("Type a title to search...", color = Color.Gray)
                        }
                    }
                }
                "My List" -> {
                    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        Text("My Watchlist", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(16.dp))
                        if (watchlist.isNotEmpty()) {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(1),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(watchlist) { item ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(200.dp)
                                            .clickable {
                                                selectedMovie = Movie(item.tmdbId, item.title, "", item.posterPath, null, 0.0, "")
                                            },
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2230)),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Box(modifier = Modifier.fillMaxSize()) {
                                            val imageUrl = "https://image.tmdb.org/t/p/w500${item.posterPath}"
                                            AsyncImage(
                                                model = imageUrl,
                                                contentDescription = item.title,
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(Color.Black.copy(alpha = 0.4f))
                                                    .padding(16.dp),
                                                contentAlignment = Alignment.BottomStart
                                            ) {
                                                Text(text = item.title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            Text("Your watchlist is empty.", color = Color.LightGray)
                        }
                    }
                }
            }
        }

        // Language Selection Dialog
        if (showLanguageDialog) {
            val languages = listOf(
                "en" to "English",
                "ta" to "Tamil (தமிழ்)",
                "hi" to "Hindi (हिन्दी)",
                "te" to "Telugu (తెలుగు)",
                "ml" to "Malayalam (മലയാളം)",
                "ko" to "Korean (한국어)",
                "es" to "Spanish (Español)",
                "fr" to "French (Français)"
            )
            AlertDialog(
                onDismissRequest = { showLanguageDialog = false },
                containerColor = Color(0xFF141925),
                title = { Text("Select Content Language", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        languages.forEach { (code, name) ->
                            Button(
                                onClick = {
                                    userLang = code
                                    userLangName = name
                                    sessionManager.preferredLanguage = code
                                    sessionManager.preferredLanguageName = name
                                    showLanguageDialog = false
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (userLang == code) Color(0xFF00A8E1) else Color(0xFF1B2230)
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(name, color = Color.White, fontSize = 15.sp)
                            }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    OutlinedButton(onClick = { showLanguageDialog = false }) {
                        Text("Cancel", color = Color.White)
                    }
                }
            )
        }

        // Details Modal with Cast Headshots
        selectedMovie?.let { movie ->
            AlertDialog(
                onDismissRequest = { selectedMovie = null },
                containerColor = Color(0xFF141925),
                title = { Text(movie.title ?: "Details", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold) },
                text = {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        val backdropUrl = "https://image.tmdb.org/t/p/w500${movie.backdropPath ?: movie.posterPath}"
                        AsyncImage(
                            model = backdropUrl,
                            contentDescription = movie.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(10.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(text = "⭐ ${movie.voteAverage ?: "8.5"}", color = Color(0xFF00A8E1), fontWeight = FontWeight.Bold)
                            Text(text = "📅 ${movie.releaseDate ?: "2026"}", color = Color(0xFFAAB4C5))
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = movie.overview ?: "No synopsis available.", color = Color(0xFFAAB4C5), fontSize = 14.sp)

                        // Cast Headshots Row
                        if (selectedMovieCast.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(text = "Top Cast", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(selectedMovieCast.take(8)) { cast ->
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.width(70.dp)
                                    ) {
                                        val profileUrl = "https://image.tmdb.org/t/p/w200${cast.profilePath}"
                                        AsyncImage(
                                            model = profileUrl,
                                            contentDescription = cast.name,
                                            modifier = Modifier
                                                .size(60.dp)
                                                .clip(RoundedCornerShape(50)),
                                            contentScale = ContentScale.Crop
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = cast.name ?: "",
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            selectedMovie = null
                            onPlayClick(movie.id, movie.title ?: "Movie", movie.posterPath)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A8E1)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("▶ Play Video", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = {
                            val item = WatchlistItem(activeProfileId, movie.id, movie.title ?: "", movie.posterPath, "movie")
                            dbManager.addToWatchlist(item)
                            watchlist = dbManager.getWatchlist(activeProfileId)
                            selectedMovie = null
                        },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("+ Watchlist", color = Color(0xFF00A8E1))
                    }
                }
            )
        }
    }
}

// Continue Watching Row with Progress Bar
@Composable
fun ContinueWatchingRow(
    title: String,
    historyItems: List<ViewingHistoryItem>,
    onItemClick: (ViewingHistoryItem) -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 10.dp)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(historyItems) { item ->
                Card(
                    modifier = Modifier
                        .width(220.dp)
                        .height(130.dp)
                        .clickable { onItemClick(item) },
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2230)),
                    shape = RoundedCornerShape(8.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        val imageUrl = "https://image.tmdb.org/t/p/w500${item.posterPath}"
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = item.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))))
                                .padding(8.dp),
                            contentAlignment = Alignment.BottomStart
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = item.title,
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "▶ Resume",
                                        color = Color(0xFF00A8E1),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                val progress = (item.progressMs.toFloat() / item.durationMs.coerceAtLeast(1L)).coerceIn(0f, 1f)
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp)),
                                    color = Color(0xFF00A8E1),
                                    trackColor = Color.Gray
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Widescreen Amazon Prime Style Thumbnail Cards
@Composable
fun WidescreenContentRow(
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
            modifier = Modifier.padding(bottom = 10.dp)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(movies) { movie ->
                Card(
                    modifier = Modifier
                        .width(220.dp)
                        .height(130.dp)
                        .clickable { onMovieClick(movie) },
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2230)),
                    shape = RoundedCornerShape(8.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        val imageUrl = "https://image.tmdb.org/t/p/w500${movie.backdropPath ?: movie.posterPath}"
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = movie.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))))
                                .padding(8.dp),
                            contentAlignment = Alignment.BottomStart
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = movie.title ?: "Unknown",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "prime",
                                    color = Color(0xFF00A8E1),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TvWidescreenContentRow(
    title: String,
    shows: List<TvShow>
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 10.dp)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(shows) { show ->
                Card(
                    modifier = Modifier
                        .width(220.dp)
                        .height(130.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2230)),
                    shape = RoundedCornerShape(8.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        val imageUrl = "https://image.tmdb.org/t/p/w500${show.backdropPath ?: show.posterPath}"
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = show.name,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))))
                                .padding(8.dp),
                            contentAlignment = Alignment.BottomStart
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = show.name ?: "Unknown",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "prime",
                                    color = Color(0xFF00A8E1),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WidescreenGridItem(movie: Movie, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2230)),
        shape = RoundedCornerShape(10.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            val imageUrl = "https://image.tmdb.org/t/p/w500${movie.backdropPath ?: movie.posterPath}"
            AsyncImage(
                model = imageUrl,
                contentDescription = movie.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))))
                    .padding(12.dp),
                contentAlignment = Alignment.BottomStart
            ) {
                Text(
                    text = movie.title ?: "Unknown",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun TvWidescreenGridItem(show: TvShow) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2230)),
        shape = RoundedCornerShape(10.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            val imageUrl = "https://image.tmdb.org/t/p/w500${show.backdropPath ?: show.posterPath}"
            AsyncImage(
                model = imageUrl,
                contentDescription = show.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))))
                    .padding(12.dp),
                contentAlignment = Alignment.BottomStart
            ) {
                Text(
                    text = show.name ?: "Unknown",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
