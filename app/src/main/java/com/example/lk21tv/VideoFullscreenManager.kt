package com.example.lk21tv

import android.app.Activity
import android.content.pm.ActivityInfo
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.widget.FrameLayout
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject

data class VideoPlaybackState(
    val hasActiveVideo: Boolean = false,
    val isPlaying: Boolean = false,
    val currentTimeSec: Double = 0.0,
    val durationSec: Double = 0.0,
    val volume: Double = 1.0,
    val isMuted: Boolean = false,
)

class VideoFullscreenManager(
    private val activity: Activity,
    private val settingsRepository: AppSettingsRepository,
) {
    private var fullscreenContainer: FrameLayout? = null
    private var customView: View? = null
    private var customViewCallback: WebChromeClient.CustomViewCallback? = null

    private val _isFullscreen = MutableStateFlow(false)
    val isFullscreen: StateFlow<Boolean> = _isFullscreen.asStateFlow()

    private val _playbackState = MutableStateFlow(VideoPlaybackState())
    val playbackState: StateFlow<VideoPlaybackState> = _playbackState.asStateFlow()

    private var activeWebView: WebView? = null

    fun attachWebView(webView: WebView) {
        activeWebView = webView
    }

    fun attachContainer(container: FrameLayout) {
        fullscreenContainer = container
    }

    fun enterFullscreen(view: View, callback: WebChromeClient.CustomViewCallback) {
        if (customView != null) {
            callback.onCustomViewHidden()
            return
        }
        val container = fullscreenContainer ?: run {
            callback.onCustomViewHidden()
            return
        }
        customView = view
        customViewCallback = callback
        container.removeAllViews()
        container.addView(
            view,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            ),
        )
        container.visibility = View.VISIBLE
        activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        applyImmersiveMode(enabled = true)
        _isFullscreen.value = true
        tryRestoreResumePosition()
        pollPlaybackState()
    }

    fun exitFullscreen() {
        val currentCustomView = customView ?: return
        saveCurrentResumePosition()
        fullscreenContainer?.apply {
            removeView(currentCustomView)
            visibility = View.GONE
        }
        customView = null
        customViewCallback?.onCustomViewHidden()
        customViewCallback = null
        activity.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        _isFullscreen.value = false
    }

    fun applyImmersiveMode(enabled: Boolean) {
        val window = activity.window
        WindowCompat.setDecorFitsSystemWindows(window, !enabled)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        if (enabled) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    fun togglePlayPause(onResult: (String) -> Unit) {
        val webView = activeWebView ?: return
        webView.evaluateJavascript(
            """
            (function() {
                var v = document.querySelector('video');
                if (!v) return 'NO_VIDEO';
                if (v.paused) { v.play().catch(function(){}); return 'PLAYING'; }
                v.pause();
                return 'PAUSED';
            })();
            """.trimIndent()
        ) { raw ->
            val result = raw.orEmpty().trim('"')
            pollPlaybackState()
            onResult(result)
        }
    }

    fun setPlaying(play: Boolean, onResult: (String) -> Unit) {
        val webView = activeWebView ?: return
        val cmd = if (play) "v.play().catch(function(){}); return 'PLAYING';" else "v.pause(); return 'PAUSED';"
        webView.evaluateJavascript(
            """
            (function() {
                var v = document.querySelector('video');
                if (!v) return 'NO_VIDEO';
                $cmd
            })();
            """.trimIndent()
        ) { raw ->
            val result = raw.orEmpty().trim('"')
            pollPlaybackState()
            onResult(result)
        }
    }

    fun seekBy(deltaSeconds: Int, onResult: (Boolean) -> Unit) {
        val webView = activeWebView ?: return
        webView.evaluateJavascript(
            """
            (function() {
                var v = document.querySelector('video');
                if (!v) return 'NO_VIDEO';
                var next = (v.currentTime || 0) + ($deltaSeconds);
                if (v.duration && isFinite(v.duration)) {
                    next = Math.max(0, Math.min(v.duration, next));
                } else {
                    next = Math.max(0, next);
                }
                v.currentTime = next;
                return 'OK';
            })();
            """.trimIndent()
        ) { raw ->
            pollPlaybackState()
            onResult(raw.orEmpty().trim('"') == "OK")
        }
    }

    fun pollPlaybackState() {
        val webView = activeWebView ?: return
        webView.evaluateJavascript(
            """
            (function() {
                var v = document.querySelector('video');
                if (!v) return JSON.stringify({ hasVideo: false });
                return JSON.stringify({
                    hasVideo: true,
                    paused: Boolean(v.paused),
                    currentTime: Number(v.currentTime || 0),
                    duration: isFinite(v.duration) ? Number(v.duration || 0) : 0,
                    volume: Number(v.volume || 1),
                    muted: Boolean(v.muted)
                });
            })();
            """.trimIndent()
        ) { raw ->
            val unquoted = raw?.trim()?.removeSurrounding("\"")
                ?.replace("\\\"", "\"")
                ?.replace("\\\\", "\\")
                ?: return@evaluateJavascript
            runCatching {
                val json = JSONObject(unquoted)
                if (!json.optBoolean("hasVideo", false)) {
                    _playbackState.value = VideoPlaybackState()
                } else {
                    _playbackState.value = VideoPlaybackState(
                        hasActiveVideo = true,
                        isPlaying = !json.optBoolean("paused", true),
                        currentTimeSec = json.optDouble("currentTime", 0.0),
                        durationSec = json.optDouble("duration", 0.0),
                        volume = json.optDouble("volume", 1.0),
                        isMuted = json.optBoolean("muted", false),
                    )
                }
            }
        }
    }

    fun saveCurrentResumePosition() {
        val webView = activeWebView ?: return
        val url = webView.url ?: return
        webView.evaluateJavascript(
            "(function(){var v=document.querySelector('video');return v?Number(v.currentTime||0):0;})();"
        ) { raw ->
            val pos = raw?.trim()?.toDoubleOrNull() ?: 0.0
            if (pos >= 5.0) {
                settingsRepository.saveResumePosition(url, pos)
            }
        }
    }

    private fun tryRestoreResumePosition() {
        val webView = activeWebView ?: return
        val url = webView.url ?: return
        val saved = settingsRepository.getResumePosition(url)
        if (saved >= 5.0) {
            webView.evaluateJavascript(
                """
                (function() {
                    var v = document.querySelector('video');
                    if (v && v.currentTime < 3 && (!isFinite(v.duration) || $saved < v.duration - 10)) {
                        v.currentTime = $saved;
                    }
                })();
                """.trimIndent(),
                null,
            )
        }
    }

    fun release() {
        if (_isFullscreen.value) {
            exitFullscreen()
        }
        activeWebView = null
        fullscreenContainer = null
    }
}
