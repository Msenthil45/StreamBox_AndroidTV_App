package com.example.cineverse.data.repository

import org.junit.Assert.assertNotNull
import org.junit.Test

class MovieRepositoryTest {

    @Test
    fun testRepositoryInitialization() {
        val repository = MovieRepository()
        assertNotNull(repository)
    }
}
