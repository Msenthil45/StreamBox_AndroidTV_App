package com.example.cineverse.data.repository

import com.example.cineverse.BuildConfig
import com.example.cineverse.data.remote.RetrofitClient

class MovieRepository {

    private val api = RetrofitClient.api
    private val apiKey = BuildConfig.TMDB_API_KEY

    suspend fun getTrendingMovies() =
        api.getTrendingMovies(apiKey)

    suspend fun getPopularMovies() =
        api.getPopularMovies(apiKey)

    suspend fun getPopularTvShows() =
        api.getPopularTvShows(apiKey)

    suspend fun getAiringTodayTvShows() =
        api.getAiringTodayTvShows(apiKey)

    suspend fun searchMovies(query: String) =
        api.searchMovies(apiKey, query)

    suspend fun searchTvShows(query: String) =
        api.searchTvShows(apiKey, query)

    suspend fun getMovieDetails(movieId: Int) =
        api.getMovieDetails(movieId, apiKey)

    suspend fun getTvShowDetails(tvId: Int) =
        api.getTvShowDetails(tvId, apiKey)

    suspend fun getSeasonDetails(tvId: Int, seasonNumber: Int) =
        api.getSeasonDetails(tvId, seasonNumber, apiKey)

    suspend fun getMovieCredits(movieId: Int) =
        api.getMovieCredits(movieId, apiKey)

    suspend fun getTvShowCredits(tvId: Int) =
        api.getTvShowCredits(tvId, apiKey)

    suspend fun getMovieRecommendations(movieId: Int) =
        api.getMovieRecommendations(movieId, apiKey)

    suspend fun getTvShowRecommendations(tvId: Int) =
        api.getTvShowRecommendations(tvId, apiKey)
}
