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
import com.example.cineverse.data.local.WatchlistItem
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
                    color = Color(0xFF080A10) // Luxury Cineverse Background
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
    val topRated: MovieResponse,
    val upcoming: MovieResponse,
    val popularTv: TvShowResponse,
    val airingTv: TvShowResponse
)

@Composable
fun CineverseMobileApp(onPlayClick: () -> Unit) {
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

    var userLang by remember { mutableStateOf(sessionManager.preferredLanguage) }
    var userLangName by remember { mutableStateOf(sessionManager.preferredLanguageName) }
    var showLanguageDialog by remember { mutableStateOf(false) }

    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var selectedMovie by remember { mutableStateOf<Movie?>(null) }
    var watchlist by remember { mutableStateOf<List<WatchlistItem>>(dbManager.getWatchlist(activeProfileId)) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    fun loadSampleDemoData() {
        trendingMovies = listOf(
            Movie(1, "The Dark Knight", "Action thriller masterpiece featuring Batman in Gotham City.", null, null, 9.0, "2008-07-18"),
            Movie(2, "Inception", "A thief who steals corporate secrets through dream-sharing technology.", null, null, 8.8, "2010-07-16"),
            Movie(3, "Interstellar", "A team of explorers travel through a wormhole in space to ensure humanity's survival.", null, null, 8.7, "2014-11-07")
        )
        popularMovies = trendingMovies
        topRatedMovies = trendingMovies
        upcomingMovies = trendingMovies
        popularTvShows = listOf(
            TvShow(1, "Breaking Bad", "A chemistry teacher diagnosed with inoperable lung cancer turns to manufacturing drugs.", null, null, 9.5, "2008-01-20"),
            TvShow(2, "Stranger Things", "When a young boy vanishes, a small town uncovers a mystery involving secret experiments.", null, null, 8.7, "2016-07-15")
        )
        airingTodayTv = popularTvShows
        languageMovies = trendingMovies
    }

    // Load data based on user language preference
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
                    errorMessage = "Offline Mode: Showing premium demo content."
                }
            }

            if (langResult != null && langResult.results.isNotEmpty()) {
                languageMovies = langResult.results
            } else {
                languageMovies = trendingMovies
            }
        } catch (_: Exception) {
            loadSampleDemoData()
            errorMessage = "Offline Mode: Showing premium demo content."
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
        topBar = {
            // Language Selection & Brand Header
            Surface(
                color = Color(0xFF141925),
                tonalElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "CINEVERSE",
                        color = Color(0xFFE5093F),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedButton(
                        onClick = { showLanguageDialog = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF65CFFF)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text("🌐 $userLangName", fontSize = 13.sp)
                    }
                }
            }
        },
        bottomBar = {
            // Premium Floating OTT Bottom Navigation Bar
            NavigationBar(
                containerColor = Color(0xFF141925),
                tonalElevation = 12.dp
            ) {
                val tabs = listOf("Home", "Movies", "TV Shows", "Search", "My List")
                tabs.forEach { tab ->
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
                                fontSize = 20.sp
                            )
                        },
                        label = { Text(tab, color = if (selectedTab == tab) Color(0xFF65CFFF) else Color.LightGray, fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = Color(0xFFE5093F).copy(alpha = 0.25f)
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
                        // Premium Featured Hero Banner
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
                                // Multi-stop Luxury Gradient Vignette
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(Color.Transparent, Color(0xFF080A10).copy(alpha = 0.8f), Color(0xFF080A10)),
                                                startY = 250f
                                            )
                                        )
                                )

                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(24.dp)
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            color = Color(0xFFE5093F),
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = "TOP 10",
                                                color = Color.White,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        Text(
                                            text = "⭐ ${featured.voteAverage ?: "9.2"} · ${featured.releaseDate?.take(4) ?: "2026"} · 4K HDR",
                                            color = Color(0xFF65CFFF),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = featured.title ?: "Featured Masterpiece",
                                        color = Color.White,
                                        fontSize = 30.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = featured.overview ?: "Experience cinematic excellence on CINEVERSE.",
                                        color = Color(0xFFAAB4C5),
                                        fontSize = 13.sp,
                                        maxLines = 2,
                                        modifier = Modifier.width(600.dp)
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Button(
                                            onClick = onPlayClick,
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE5093F)),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text("▶ Play Movie", color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(
                                            onClick = { selectedMovie = featured },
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
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF65CFFF)),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(if (watchlist.any { it.tmdbId == featured.id }) "✓ In Watchlist" else "+ Watchlist")
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        errorMessage?.let {
                            Text(text = it, color = Color(0xFFFFCC00), fontSize = 13.sp, modifier = Modifier.padding(horizontal = 20.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        // Dynamic Language Preference Row
                        if (languageMovies.isNotEmpty()) {
                            ContentRow(title = "🌟 Top $userLangName Movies", movies = languageMovies, onMovieClick = { selectedMovie = it })
                            Spacer(modifier = Modifier.height(20.dp))
                        }

                        if (trendingMovies.isNotEmpty()) {
                            ContentRow(title = "🔥 Trending Today", movies = trendingMovies, onMovieClick = { selectedMovie = it })
                        }
                        if (popularMovies.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(24.dp))
                            ContentRow(title = "🎬 Popular Movies", movies = popularMovies, onMovieClick = { selectedMovie = it })
                        }
                        if (topRatedMovies.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(24.dp))
                            ContentRow(title = "🏆 Top Rated Movies", movies = topRatedMovies, onMovieClick = { selectedMovie = it })
                        }
                        if (upcomingMovies.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(24.dp))
                            ContentRow(title = "🚀 Upcoming Movies", movies = upcomingMovies, onMovieClick = { selectedMovie = it })
                        }
                        if (popularTvShows.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(24.dp))
                            TvContentRow(title = "📺 Popular TV Shows", shows = popularTvShows)
                        }
                        if (airingTodayTv.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(24.dp))
                            TvContentRow(title = "📡 Airing Today TV Shows", shows = airingTodayTv)
                        }
                        Spacer(modifier = Modifier.height(40.dp))
                    }
                }
                "Movies" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                    ) {
                        Text("All Movies Catalog ($userLangName)", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(16.dp))
                        val allMovies = (languageMovies + trendingMovies + popularMovies + topRatedMovies).distinctBy { it.id }
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(allMovies) { movie ->
                                MovieGridItem(movie = movie, onClick = { selectedMovie = movie })
                            }
                        }
                    }
                }
                "TV Shows" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                    ) {
                        Text("All TV Shows Catalog", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(16.dp))
                        val allShows = (popularTvShows + airingTodayTv).distinctBy { it.id }
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(allShows) { show ->
                                TvGridItem(show = show)
                            }
                        }
                    }
                }
                "Search" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                    ) {
                        Text("Search Catalog", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(14.dp))
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("Search movies or TV shows...") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF65CFFF),
                                unfocusedBorderColor = Color.Gray,
                                focusedLabelColor = Color(0xFF65CFFF)
                            )
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        if (searchResults.isNotEmpty()) {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(searchResults) { movie ->
                                    MovieGridItem(movie = movie, onClick = { selectedMovie = movie })
                                }
                            }
                        } else if (searchQuery.isNotBlank()) {
                            Text("No results found for '$searchQuery'.", color = Color.LightGray, fontSize = 15.sp)
                        } else {
                            Text("Type a movie title to search...", color = Color.Gray, fontSize = 15.sp)
                        }
                    }
                }
                "My List" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                    ) {
                        Text("My Watchlist", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(16.dp))
                        if (watchlist.isNotEmpty()) {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(watchlist) { item ->
                                    Card(
                                        modifier = Modifier
                                            .height(220.dp)
                                            .clickable {
                                                selectedMovie = Movie(item.tmdbId, item.title, "", item.posterPath, null, 0.0, "")
                                            },
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2230)),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Column(modifier = Modifier.fillMaxSize()) {
                                            val imageUrl = "https://image.tmdb.org/t/p/w500${item.posterPath}"
                                            AsyncImage(
                                                model = imageUrl,
                                                contentDescription = item.title,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(175.dp),
                                                contentScale = ContentScale.Crop
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(6.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = item.title,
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
                        } else {
                            Text("Your watchlist is empty. Add movies from Home or Search!", color = Color.LightGray, fontSize = 15.sp)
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
                                    containerColor = if (userLang == code) Color(0xFFE5093F) else Color(0xFF1B2230)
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

        // Luxury Details Modal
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
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(text = "⭐ ${movie.voteAverage ?: "8.5"}", color = Color(0xFF65CFFF), fontWeight = FontWeight.Bold)
                            Text(text = "📅 ${movie.releaseDate ?: "2026"}", color = Color(0xFFAAB4C5))
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = movie.overview ?: "No synopsis available.", color = Color(0xFFAAB4C5), fontSize = 14.sp)
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            selectedMovie = null
                            onPlayClick()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE5093F)),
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
                        Text("+ Add to Watchlist", color = Color(0xFF65CFFF))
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
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(movies) { movie ->
                Card(
                    modifier = Modifier
                        .width(140.dp)
                        .height(210.dp)
                        .clickable { onMovieClick(movie) },
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2230)),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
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
                                .padding(6.dp),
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
    shows: List<TvShow>
) {
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(shows) { show ->
                Card(
                    modifier = Modifier
                        .width(140.dp)
                        .height(210.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2230)),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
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
                                .padding(6.dp),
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

@Composable
fun MovieGridItem(movie: Movie, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .height(230.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2230)),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            val imageUrl = "https://image.tmdb.org/t/p/w500${movie.posterPath}"
            AsyncImage(
                model = imageUrl,
                contentDescription = movie.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp),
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

@Composable
fun TvGridItem(show: TvShow) {
    Card(
        modifier = Modifier.height(230.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2230)),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            val imageUrl = "https://image.tmdb.org/t/p/w500${show.posterPath}"
            AsyncImage(
                model = imageUrl,
                contentDescription = show.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp),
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
