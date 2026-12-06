package com.example.cineverse.data.repository

import com.example.cineverse.BuildConfig
import org.junit.Assert.assertNotNull
import org.junit.Test

class MovieRepositoryTest {

    @Test
    fun testRepositoryInitialization() {
        val repository = MovieRepository()
        assertNotNull(repository)
    }

    @Test
    fun testApiKeyIsPresentOrConfigured() {
        val apiKey = BuildConfig.TMDB_API_KEY
        assertNotNull(apiKey)
    }
}
