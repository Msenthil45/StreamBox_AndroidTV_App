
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

    suspend fun searchMovies(query: String) =
        api.searchMovies(apiKey, query)

    suspend fun getMovieDetails(movieId: Int) =
        api.getMovieDetails(movieId, apiKey)
}
