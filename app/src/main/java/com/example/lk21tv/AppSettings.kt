package com.example.lk21tv

import android.content.Context
import android.webkit.CookieManager
import android.webkit.WebSettings
import android.webkit.WebStorage
import android.webkit.WebView
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.tvSettingsDataStore by preferencesDataStore(name = "lk21_tv_settings")

enum class ConnectionQuality(val label: String, val loadsImages: Boolean, val prefetchHint: String) {
    AUTO(label = "Otomatis", loadsImages = true, prefetchHint = "auto"),
    DATA_SAVER(label = "Hemat Data", loadsImages = false, prefetchHint = "none"),
    HIGH(label = "Tinggi (HD)", loadsImages = true, prefetchHint = "metadata"),
}

enum class CacheMode(val label: String, val webViewCacheMode: Int) {
    DEFAULT(label = "Normal", webViewCacheMode = WebSettings.LOAD_DEFAULT),
    PREFER_CACHE(label = "Utamakan Cache", webViewCacheMode = WebSettings.LOAD_CACHE_ELSE_NETWORK),
    NO_CACHE(label = "Tanpa Cache", webViewCacheMode = WebSettings.LOAD_NO_CACHE),
}

data class TvSettingsState(
    val connectionQuality: ConnectionQuality = ConnectionQuality.AUTO,
    val cacheMode: CacheMode = CacheMode.DEFAULT,
    val fullscreenEnabled: Boolean = true,
    val autoOpenWebsite: Boolean = false,
    val lastVisitedUrl: String = TvConstants.SOURCE_URL,
)

object TvConstants {
    const val SOURCE_URL = "https://tv14.lk21official.cc/"
    const val ALLOWED_ROOT_DOMAIN = "lk21official.cc"
    const val MAX_RESUME_ENTRIES = 20
}

class AppSettingsRepository(private val context: Context) {

    private object Keys {
        val CONNECTION_QUALITY = intPreferencesKey("connection_quality")
        val CACHE_MODE = intPreferencesKey("cache_mode")
        val FULLSCREEN_ENABLED = booleanPreferencesKey("fullscreen_enabled")
        val AUTO_OPEN_WEBSITE = booleanPreferencesKey("auto_open_website")
        val LAST_VISITED_URL = stringPreferencesKey("last_visited_url")
    }

    private val resumePrefs = context.getSharedPreferences("lk21_resume_positions", Context.MODE_PRIVATE)

    val settingsFlow: Flow<TvSettingsState> = context.tvSettingsDataStore.data.map { prefs ->
        val qualityOrdinal = prefs[Keys.CONNECTION_QUALITY] ?: ConnectionQuality.AUTO.ordinal
        val cacheOrdinal = prefs[Keys.CACHE_MODE] ?: CacheMode.DEFAULT.ordinal
        TvSettingsState(
            connectionQuality = ConnectionQuality.entries.getOrElse(qualityOrdinal) { ConnectionQuality.AUTO },
            cacheMode = CacheMode.entries.getOrElse(cacheOrdinal) { CacheMode.DEFAULT },
            fullscreenEnabled = prefs[Keys.FULLSCREEN_ENABLED] ?: true,
            autoOpenWebsite = prefs[Keys.AUTO_OPEN_WEBSITE] ?: false,
            lastVisitedUrl = prefs[Keys.LAST_VISITED_URL]?.takeIf { TvUrlSecurity.isAllowedNavigationUrl(it) }
                ?: TvConstants.SOURCE_URL,
        )
    }

    suspend fun setConnectionQuality(quality: ConnectionQuality) {
        context.tvSettingsDataStore.edit { it[Keys.CONNECTION_QUALITY] = quality.ordinal }
    }

    suspend fun setCacheMode(mode: CacheMode) {
        context.tvSettingsDataStore.edit { it[Keys.CACHE_MODE] = mode.ordinal }
    }

    suspend fun setFullscreenEnabled(enabled: Boolean) {
        context.tvSettingsDataStore.edit { it[Keys.FULLSCREEN_ENABLED] = enabled }
    }

    suspend fun setAutoOpenWebsite(enabled: Boolean) {
        context.tvSettingsDataStore.edit { it[Keys.AUTO_OPEN_WEBSITE] = enabled }
    }

    suspend fun setLastVisitedUrl(url: String) {
        if (!TvUrlSecurity.isAllowedNavigationUrl(url)) return
        context.tvSettingsDataStore.edit { it[Keys.LAST_VISITED_URL] = url }
    }

    fun saveResumePosition(pageUrl: String, positionSeconds: Double) {
        if (!TvUrlSecurity.isAllowedNavigationUrl(pageUrl) || positionSeconds < 5.0) return
        val key = sanitizeResumeKey(pageUrl)
        val editor = resumePrefs.edit()
        val allEntries = resumePrefs.all
        if (allEntries.size >= TvConstants.MAX_RESUME_ENTRIES && !allEntries.containsKey(key)) {
            allEntries.keys.firstOrNull()?.let { editor.remove(it) }
        }
        editor.putFloat(key, positionSeconds.toFloat()).apply()
    }

    fun getResumePosition(pageUrl: String): Double {
        if (!TvUrlSecurity.isAllowedNavigationUrl(pageUrl)) return 0.0
        return resumePrefs.getFloat(sanitizeResumeKey(pageUrl), 0f).toDouble()
    }

    suspend fun clearSessionData(webView: WebView?) {
        val cookieManager = CookieManager.getInstance()
        cookieManager.removeAllCookies(null)
        cookieManager.flush()
        WebStorage.getInstance().deleteAllData()
        resumePrefs.edit().clear().apply()
        webView?.let { view ->
            view.clearCache(true)
            view.clearFormData()
            view.clearHistory()
        }
        context.tvSettingsDataStore.edit { it[Keys.LAST_VISITED_URL] = TvConstants.SOURCE_URL }
    }

    private fun sanitizeResumeKey(url: String): String =
        url.substringBefore('#').trimEnd('/').hashCode().toString()
}
