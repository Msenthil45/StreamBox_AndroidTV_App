package com.example.cineverse.data.model

import com.google.gson.annotations.SerializedName

data class CastMember(
    @SerializedName("id")
    val id: Int,
    @SerializedName("name")
    val name: String?,
    @SerializedName("character")
    val character: String?,
    @SerializedName("profile_path")
    val profilePath: String?
)
