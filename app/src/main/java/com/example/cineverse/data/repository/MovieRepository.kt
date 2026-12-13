package com.example.cineverse.data.repository

import com.example.cineverse.BuildConfig
import com.example.cineverse.data.remote.RetrofitClient
import com.example.cineverse.data.util.Result
import retrofit2.HttpException
import java.io.IOException

class MovieRepository {

    private val api = RetrofitClient.api
    private val apiKey = BuildConfig.TMDB_API_KEY

    suspend fun getTrendingMovies() = api.getTrendingMovies(apiKey)
    suspend fun getTrendingMoviesWeek() = api.getTrendingMoviesWeek(apiKey)
    suspend fun getPopularMovies() = api.getPopularMovies(apiKey)
    suspend fun getTopRatedMovies() = api.getTopRatedMovies(apiKey)
    suspend fun getUpcomingMovies() = api.getUpcomingMovies(apiKey)
    suspend fun getPopularTvShows() = api.getPopularTvShows(apiKey)
    suspend fun getTopRatedTvShows() = api.getTopRatedTvShows(apiKey)
    suspend fun getAiringTodayTvShows() = api.getAiringTodayTvShows(apiKey)
    suspend fun discoverMoviesByLanguage(languageCode: String) = api.discoverMoviesByLanguage(apiKey, languageCode)
    suspend fun discoverTvByLanguage(languageCode: String) = api.discoverTvByLanguage(apiKey, languageCode)
    suspend fun searchMovies(query: String) = api.searchMovies(apiKey, query)
    suspend fun searchTvShows(query: String) = api.searchTvShows(apiKey, query)
    suspend fun getMovieDetails(movieId: Int) = api.getMovieDetails(movieId, apiKey)
    suspend fun getTvShowDetails(tvId: Int) = api.getTvShowDetails(tvId, apiKey)
    suspend fun getSeasonDetails(tvId: Int, seasonNumber: Int) = api.getSeasonDetails(tvId, seasonNumber, apiKey)
    suspend fun getMovieCredits(movieId: Int) = api.getMovieCredits(movieId, apiKey)
    suspend fun getTvShowCredits(tvId: Int) = api.getTvShowCredits(tvId, apiKey)
    suspend fun getMovieRecommendations(movieId: Int) = api.getMovieRecommendations(movieId, apiKey)
    suspend fun getTvShowRecommendations(tvId: Int) = api.getTvShowRecommendations(tvId, apiKey)

    // Professional Result-based error handling wrapper
    suspend fun <T> safeApiCall(apiCall: suspend () -> T): Result<T> {
        return try {
            Result.Success(apiCall())
        } catch (e: IOException) {
            Result.Error("Network error. Please check your internet connection.", e)
        } catch (e: HttpException) {
            Result.Error("Server error (${e.code()}): Please try again later.", e)
        } catch (e: Exception) {
            Result.Error("Unexpected error: ${e.localizedMessage ?: "Unknown error"}", e)
        }
    }
}
