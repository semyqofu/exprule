package com.semyqofu.exprule.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.semyqofu.exprule.R
import com.semyqofu.exprule.data.model.ApiCredentials
import com.semyqofu.exprule.data.model.AppSettings
import com.semyqofu.exprule.data.model.ComicBookmark
import com.semyqofu.exprule.data.model.ContentSource
import com.semyqofu.exprule.data.model.Rule34Post
import com.semyqofu.exprule.data.model.SavedCollection
import java.io.File

class ExpruleStorage(private val context: Context) {
    private val gson = Gson()

    private val securePrefs: SharedPreferences by lazy {
        runCatching {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            EncryptedSharedPreferences.create(
                context,
                "exprule_secure_auth",
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        }.getOrElse {
            context.getSharedPreferences("exprule_auth_fallback", Context.MODE_PRIVATE)
        }
    }

    private val favoritesFile get() = File(context.filesDir, "favorites.json")
    private val collectionsFile get() = File(context.filesDir, "collections.json")
    private val historyFile get() = File(context.filesDir, "search_history.json")
    private val downloadedFile get() = File(context.filesDir, "downloaded_ids.json")
    private val bookmarksFile get() = File(context.filesDir, "comic_bookmarks.json")
    private val settingsFile get() = File(context.filesDir, "settings.json")

    fun loadCredentials(): ApiCredentials {
        val userId = securePrefs.getString(KEY_USER_ID, "").orEmpty()
        val apiKey = securePrefs.getString(KEY_API_KEY, "").orEmpty()
        return ApiCredentials(userId = userId, apiKey = apiKey)
    }

    fun saveCredentials(credentials: ApiCredentials) {
        securePrefs.edit()
            .putString(KEY_USER_ID, credentials.userId.trim())
            .putString(KEY_API_KEY, credentials.apiKey.trim())
            .apply()
    }

    fun clearCredentials() {
        securePrefs.edit()
            .remove(KEY_USER_ID)
            .remove(KEY_API_KEY)
            .apply()
    }

    fun loadGelbooruCredentials(): ApiCredentials {
        val userId = securePrefs.getString(KEY_GELBOORU_USER_ID, "").orEmpty()
        val apiKey = securePrefs.getString(KEY_GELBOORU_API_KEY, "").orEmpty()
        return ApiCredentials(userId = userId, apiKey = apiKey)
    }

    fun saveGelbooruCredentials(credentials: ApiCredentials) {
        securePrefs.edit()
            .putString(KEY_GELBOORU_USER_ID, credentials.userId.trim())
            .putString(KEY_GELBOORU_API_KEY, credentials.apiKey.trim())
            .apply()
    }

    fun clearGelbooruCredentials() {
        securePrefs.edit()
            .remove(KEY_GELBOORU_USER_ID)
            .remove(KEY_GELBOORU_API_KEY)
            .apply()
    }

    fun loadFavorites(): List<Rule34Post> = readJsonFile(
        favoritesFile,
        object : TypeToken<List<Rule34Post>>() {}.type,
        emptyList()
    )

    fun saveFavorites(posts: List<Rule34Post>) = writeJsonFile(favoritesFile, posts)

    fun loadCollections(): List<SavedCollection> = readJsonFile(
        collectionsFile,
        object : TypeToken<List<SavedCollection>>() {}.type,
        defaultCollections()
    )

    fun saveCollections(collections: List<SavedCollection>) = writeJsonFile(collectionsFile, collections)

    fun loadSearchHistory(): List<String> = readJsonFile(
        historyFile,
        object : TypeToken<List<String>>() {}.type,
        emptyList()
    )

    fun saveSearchHistory(history: List<String>) = writeJsonFile(historyFile, history.take(30))

    fun loadDownloadedIds(): Set<Long> = readJsonFile(
        downloadedFile,
        object : TypeToken<Set<Long>>() {}.type,
        emptySet()
    )

    fun saveDownloadedIds(ids: Set<Long>) = writeJsonFile(downloadedFile, ids)

    fun loadComicBookmarks(): Map<Long, ComicBookmark> = readJsonFile(
        bookmarksFile,
        object : TypeToken<Map<Long, ComicBookmark>>() {}.type,
        emptyMap()
    )

    fun saveComicBookmarks(bookmarks: Map<Long, ComicBookmark>) = writeJsonFile(bookmarksFile, bookmarks)

    fun loadSettings(): AppSettings = runCatching {
        if (!settingsFile.exists()) return AppSettings()
        val raw = gson.fromJson(settingsFile.readText(), AppSettings::class.java) ?: return AppSettings()
        @Suppress("USELESS_ELVIS")
        val safeSources = (raw.enabledSources ?: emptyList())
            .filter { ContentSource.fromId(it) != null }
            .distinct()
            .ifEmpty { listOf(ContentSource.RULE34.id) }
        raw.copy(enabledSources = safeSources)
    }.getOrElse { AppSettings() }

    fun saveSettings(settings: AppSettings) = writeJsonFile(settingsFile, settings)

    private fun <T> readJsonFile(file: File, type: java.lang.reflect.Type, fallback: T): T =
        runCatching {
            if (!file.exists()) return fallback
            gson.fromJson<T>(file.readText(), type) ?: fallback
        }.getOrElse { fallback }

    private fun writeJsonFile(file: File, value: Any) {
        runCatching {
            file.writeText(gson.toJson(value))
        }
    }

    private fun defaultCollections(): List<SavedCollection> = listOf(
        SavedCollection("preset_highres", context.getString(R.string.preset_highres), "highres score:>100"),
        SavedCollection("preset_animated", context.getString(R.string.preset_animated), "animated score:>50"),
        SavedCollection("preset_safe", context.getString(R.string.preset_safe), "rating:safe score:>50"),
        SavedCollection("preset_video", context.getString(R.string.preset_video), "video sound")
    )

    companion object {
        private const val KEY_USER_ID = "rule34_user_id"
        private const val KEY_API_KEY = "rule34_api_key"
        private const val KEY_GELBOORU_USER_ID = "gelbooru_user_id"
        private const val KEY_GELBOORU_API_KEY = "gelbooru_api_key"
    }
}
