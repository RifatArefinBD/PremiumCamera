package com.example.premiumcamera.filters

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import androidx.annotation.IntRes
import java.io.File

class FilterRepository(private val ctx: Context) {

    private const val PREFS_NAME = "PremiumCameraFilters"
    private const val KEY_FAVOURITES = "favourite_ids"

    data class FilterEntry(
        val id: String,
        @IntRes val nameRes: Int,
        val cubeUri: Uri?,
        var isFavorite: Boolean = false
    )

    fun getAllFilters(): List<FilterEntry> {
        val entries = mutableListOf<FilterEntry>()
        // 50 built-in filters from assets/luts/
        for (i in 1..50) {
            val nameId = ctx.resources.getIdentifier("filter_${String.format("%02d", i)}", "string", ctx.packageName) ?: 0
            entries.add(FilterEntry(
                id = "filter_${String.format("%02d", i)}",
                nameRes = nameId,
                cubeUri = null,
                isFavorite = isInFavorites("filter_${String.format("%02d", i)}")
            ))
        }
        entries.sortBy { (e) -> (e.isFavorite ? 0 : 1, e.nameRes) }
        return entries
    }

    fun toggleFavorite(id: String) {
        val prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val set = prefs.getStringSet(KEY_FAVOURITES, mutableSetOf()).toMutableSet()
        if (set.contains(id)) set.remove(id) else set.add(id)
        prefs.edit().putStringSet(KEY_FAVOURITES, set).apply()
    }

    private fun isInFavorites(id: String): Boolean {
        val prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getStringSet(KEY_FAVOURITES, mutableSetOf()).contains(id)
    }

    fun importedLuts(): MutableList<Uri> {
        val prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString("imported_luts", "[]")
        // Simplified: return empty list, real impl would parse JSON
        return mutableListOf()
    }

    fun addImportedLut(uri: Uri) {
        val prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val current = prefs.getStringSet("imported_luts", mutableSetOf()).toMutableSet()
        current.add(uri.toString())
        prefs.edit().putStringSet("imported_luts", current).apply()
    }
}
