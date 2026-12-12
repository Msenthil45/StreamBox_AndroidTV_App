package com.example.cineverse.data.local

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

data class Profile(
    val id: String,
    val name: String,
    val avatarColor: String = "#E5093F"
)

data class WatchlistItem(
    val profileId: String,
    val tmdbId: Int,
    val title: String,
    val posterPath: String?,
    val mediaType: String
)

data class ViewingHistoryItem(
    val profileId: String,
    val tmdbId: Int,
    val title: String,
    val posterPath: String?,
    val progressMs: Long,
    val durationMs: Long
)

class LocalDatabaseManager(context: Context) {
    private val prefs = context.getSharedPreferences("cineverse_local_db", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun getProfiles(): List<Profile> {
        val json = prefs.getString("profiles", null) ?: return listOf(Profile("default_1", "Main User", "#E5093F"))
        val type = object : TypeToken<List<Profile>>() {}.type
        return gson.fromJson(json, type)
    }

    fun saveProfiles(profiles: List<Profile>) {
        val json = gson.toJson(profiles)
        prefs.edit().putString("profiles", json).apply()
    }

    fun getActiveProfileId(): String {
        return prefs.getString("active_profile_id", "default_1") ?: "default_1"
    }

    fun setActiveProfileId(id: String) {
        prefs.edit().putString("active_profile_id", id).apply()
    }

    fun getWatchlist(profileId: String): List<WatchlistItem> {
        val json = prefs.getString("watchlist_$profileId", null) ?: return emptyList()
        val type = object : TypeToken<List<WatchlistItem>>() {}.type
        return gson.fromJson(json, type)
    }

    fun addToWatchlist(item: WatchlistItem) {
        val list = getWatchlist(item.profileId).toMutableList()
        if (list.none { it.tmdbId == item.tmdbId }) {
            list.add(item)
            val json = gson.toJson(list)
            prefs.edit().putString("watchlist_${item.profileId}", json).apply()
        }
    }

    fun removeFromWatchlist(profileId: String, tmdbId: Int) {
        val list = getWatchlist(profileId).filter { it.tmdbId != tmdbId }
        val json = gson.toJson(list)
        prefs.edit().putString("watchlist_$profileId", json).apply()
    }

    fun getHistory(profileId: String): List<ViewingHistoryItem> {
        val json = prefs.getString("history_$profileId", null) ?: return emptyList()
        val type = object : TypeToken<List<ViewingHistoryItem>>() {}.type
        return gson.fromJson(json, type)
    }

    fun saveHistory(item: ViewingHistoryItem) {
        val list = getHistory(item.profileId).filter { it.tmdbId != item.tmdbId }.toMutableList()
        list.add(0, item)
        val json = gson.toJson(list)
        prefs.edit().putString("history_${item.profileId}", json).apply()
    }
}
