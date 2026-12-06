package com.example.cineverse.data.model

import com.google.gson.annotations.SerializedName

data class SeasonDetails(
    @SerializedName("_id")
    val id: String?,
    @SerializedName("name")
    val name: String?,
    @SerializedName("overview")
    val overview: String?,
    @SerializedName("season_number")
    val seasonNumber: Int,
    @SerializedName("episodes")
    val episodes: List<Episode>?
)
