package com.example.lk21tv

import android.content.Context
import android.content.pm.ActivityInfo
import android.media.AudioManager
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebView
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.lifecycleScope
import com.example.R
import com.example.ui.theme.Lk21TvTheme
import com.example.ui.theme.TvAmberFocus
import com.example.ui.theme.TvBorderSubtle
import com.example.ui.theme.TvObsidian
import com.example.ui.theme.TvSurface
import com.example.ui.theme.TvTextPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var settingsRepository: AppSettingsRepository
    private lateinit var networkMonitor: TvNetworkMonitor
    private lateinit var fullscreenManager: VideoFullscreenManager
    private lateinit var audioManager: AudioManager

    private var webView: WebView? = null
    private var webViewVersion: String = "Sistem"

    private val currentDestination = MutableStateFlow(TvDestination.HOME)
    private val isMenuOpen = MutableStateFlow(false)
    private val showExitDialog = MutableStateFlow(false)
    private val showClearSessionDialog = MutableStateFlow(false)
    private val showFullscreenControls = MutableStateFlow(false)

    private val loadProgress = MutableStateFlow(0)
    private val pageTitle = MutableStateFlow("")
    private val canGoBack = MutableStateFlow(false)
    private val currentWebError = MutableStateFlow<WebLoadError?>(null)
    private val hasLoadedOnce = MutableStateFlow(false)
    private val pendingUrl = MutableStateFlow<String?>(null)
    private val webViewGeneration = MutableStateFlow(0)

    private val osdMessage = MutableStateFlow<String?>(null)
    private val osdIcon = MutableStateFlow<ImageVector?>(null)
    private val osdVolumePercent = MutableStateFlow<Int?>(null)
    private var osdHideJobId = 0
    private var fsControlsHideId = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE

        settingsRepository = AppSettingsRepository(applicationContext)
        networkMonitor = TvNetworkMonitor(applicationContext)
        fullscreenManager = VideoFullscreenManager(this, settingsRepository)
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        webViewVersion = TvWebViewFactory.resolveWebViewVersion(applicationContext)

        networkMonitor.start()

        lifecycleScope.launch {
            val initialSettings = settingsRepository.settingsFlow.first()
            fullscreenManager.applyImmersiveMode(initialSettings.fullscreenEnabled)
            if (initialSettings.autoOpenWebsite) {
                currentDestination.value = TvDestination.WEBVIEW
            }
        }

        lifecycleScope.launch {
            settingsRepository.settingsFlow.collect { state ->
                fullscreenManager.applyImmersiveMode(state.fullscreenEnabled || fullscreenManager.isFullscreen.value)
                webView?.let { TvWebViewFactory.applyDynamicSettings(it, state) }
            }
        }

        setContent {
            Lk21TvTheme {
                val settings by settingsRepository.settingsFlow.collectAsState(initial = TvSettingsState())
                val isOnline by networkMonitor.isConnected.collectAsState()
                val destination by currentDestination.collectAsState()
                val menuOpen by isMenuOpen.collectAsState()
                val exitDialog by showExitDialog.collectAsState()
                val clearDialog by showClearSessionDialog.collectAsState()
                val isFullscreen by fullscreenManager.isFullscreen.collectAsState()
                val playback by fullscreenManager.playbackState.collectAsState()
                val fsControlsVisible by showFullscreenControls.collectAsState()
                val progress by loadProgress.collectAsState()
                val title by pageTitle.collectAsState()
                val webCanGoBack by canGoBack.collectAsState()
                val webError by currentWebError.collectAsState()
                val loadedOnce by hasLoadedOnce.collectAsState()
                val generation by webViewGeneration.collectAsState()
                val toastText by osdMessage.collectAsState()
                val toastIcon by osdIcon.collectAsState()
                val toastVolume by osdVolumePercent.collectAsState()

                // Poll HTML5 playback state while in fullscreen video
                LaunchedEffect(isFullscreen) {
                    while (isFullscreen) {
                        fullscreenManager.pollPlaybackState()
                        delay(1000L)
                    }
                }

                // Trigger initial WebView URL load when entering WebView screen
                LaunchedEffect(destination, loadedOnce) {
                    if (destination == TvDestination.WEBVIEW && !loadedOnce && pendingUrl.value == null) {
                        val targetUrl = settings.lastVisitedUrl
                        if (networkMonitor.refreshNow()) {
                            loadWebsiteUrl(targetUrl)
                        } else {
                            currentWebError.value = WebLoadError.Network(-1, getString(R.string.error_offline_desc), targetUrl)
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(TvObsidian),
                ) {
                    // Persistent WebView host mounted when active or already loaded
                    if (destination == TvDestination.WEBVIEW || loadedOnce) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            androidx.compose.runtime.key(generation) {
                            AndroidView(
                                factory = { ctx ->
                                    val container = FrameLayout(ctx).apply {
                                        layoutParams = ViewGroup.LayoutParams(
                                            ViewGroup.LayoutParams.MATCH_PARENT,
                                            ViewGroup.LayoutParams.MATCH_PARENT,
                                        )
                                        setBackgroundColor(android.graphics.Color.parseColor("#07090D"))
                                    }
                                    val createdWebView = webView ?: TvWebViewFactory.createConfiguredWebView(
                                        context = ctx,
                                        settingsState = settings,
                                        fullscreenManager = fullscreenManager,
                                        onPageStarted = { url ->
                                            currentWebError.value = null
                                            lifecycleScope.launch { settingsRepository.setLastVisitedUrl(url) }
                                        },
                                        onPageFinished = { url, back, _ ->
                                            canGoBack.value = back
                                            loadProgress.value = 100
                                            if (TvUrlSecurity.isAllowedNavigationUrl(url)) {
                                                lifecycleScope.launch { settingsRepository.setLastVisitedUrl(url) }
                                            }
                                        },
                                        onProgressChanged = { p -> loadProgress.value = p },
                                        onTitleChanged = { t -> pageTitle.value = t },
                                        onError = { err -> currentWebError.value = err },
                                        onBlockedNavigation = {
                                            showOsd(
                                                getString(R.string.error_blocked_domain),
                                                Icons.Filled.Security,
                                            )
                                        },
                                        onRenderProcessGone = {
                                            handleRenderProcessGone()
                                        },
                                    ).also { webView = it }

                                    if (createdWebView.parent != null) {
                                        (createdWebView.parent as ViewGroup).removeView(createdWebView)
                                    }
                                    container.addView(
                                        createdWebView,
                                        FrameLayout.LayoutParams(
                                            ViewGroup.LayoutParams.MATCH_PARENT,
                                            ViewGroup.LayoutParams.MATCH_PARENT,
                                        ),
                                    )
                                    pendingUrl.value?.let { urlToLoad ->
                                        pendingUrl.value = null
                                        hasLoadedOnce.value = true
                                        createdWebView.loadUrl(urlToLoad)
                                    }
                                    container
                                },
                                modifier = Modifier.fillMaxSize(),
                            )
                            }

                            // Thin top loading bar
                            AnimatedVisibility(
                                visible = destination == TvDestination.WEBVIEW && progress in 1..99 && !isFullscreen,
                                enter = fadeIn(),
                                exit = fadeOut(),
                                modifier = Modifier.align(Alignment.TopCenter),
                            ) {
                                LinearProgressIndicator(
                                    progress = { progress / 100f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp),
                                    color = TvAmberFocus,
                                    trackColor = TvObsidian,
                                )
                            }

                            // Subtle floating TV Menu pill in top-left corner while browsing
                            AnimatedVisibility(
                                visible = destination == TvDestination.WEBVIEW && !menuOpen && !isFullscreen && webError == null,
                                enter = fadeIn(),
                                exit = fadeOut(),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(16.dp),
                            ) {
                                TvFloatingMenuChip(
                                    onClick = { isMenuOpen.value = true },
                                )
                            }

                            // Error / Offline overlay inside WebView mode
                            if (destination == TvDestination.WEBVIEW && (webError != null || !isOnline) && !isFullscreen) {
                                TvWebErrorOverlay(
                                    error = webError,
                                    isOffline = !isOnline,
                                    onRetry = { reloadWebsite() },
                                    onGoHome = { currentDestination.value = TvDestination.HOME },
                                    onOpenMenu = { isMenuOpen.value = true },
                                )
                            }
                        }
                    }

                    // Active non-WebView screens cover WebView cleanly
                    when (destination) {
                        TvDestination.HOME -> TvHomeScreen(
                            isOnline = isOnline,
                            hasPreviousSession = loadedOnce && settings.lastVisitedUrl != TvConstants.SOURCE_URL,
                            onOpenWebsiteHome = { openWebsiteHome() },
                            onContinueWebsite = {
                                currentDestination.value = TvDestination.WEBVIEW
                                currentWebError.value = null
                                if (!loadedOnce) loadWebsiteUrl(settings.lastVisitedUrl)
                            },
                            onOpenMenu = { isMenuOpen.value = true },
                            onOpenSettings = { currentDestination.value = TvDestination.SETTINGS },
                            onOpenInfo = { currentDestination.value = TvDestination.INFO },
                        )

                        TvDestination.SETTINGS -> TvSettingsScreen(
                            settings = settings,
                            webViewVersion = webViewVersion,
                            onBack = { currentDestination.value = TvDestination.HOME },
                            onSelectQuality = { q -> lifecycleScope.launch { settingsRepository.setConnectionQuality(q) } },
                            onSelectCacheMode = { m -> lifecycleScope.launch { settingsRepository.setCacheMode(m) } },
                            onToggleFullscreen = { enabled ->
                                lifecycleScope.launch { settingsRepository.setFullscreenEnabled(enabled) }
                            },
                            onToggleAutoOpen = { enabled ->
                                lifecycleScope.launch { settingsRepository.setAutoOpenWebsite(enabled) }
                            },
                            onRequestClearSession = { showClearSessionDialog.value = true },
                        )

                        TvDestination.INFO -> TvInfoScreen(
                            webViewVersion = webViewVersion,
                            onBack = { currentDestination.value = TvDestination.HOME },
                        )

                        TvDestination.WEBVIEW -> Unit
                    }

                    // Dedicated fullscreen video container above WebView & Compose screens
                    AndroidView(
                        factory = { ctx ->
                            FrameLayout(ctx).apply {
                                layoutParams = ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                )
                                setBackgroundColor(android.graphics.Color.BLACK)
                                visibility = View.GONE
                                fullscreenManager.attachContainer(this)
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                    )

                    // Optional remote playback controls overlay in fullscreen HTML5 video
                    TvFullscreenVideoOverlay(
                        visible = isFullscreen && fsControlsVisible,
                        playback = playback,
                        pageTitle = title,
                        onRewind = { triggerSeek(-10) },
                        onPlayPause = { triggerPlayPause() },
                        onForward = { triggerSeek(10) },
                        onExitFullscreen = {
                            fullscreenManager.exitFullscreen()
                            showFullscreenControls.value = false
                        },
                    )

                    // Collapsible 7-item TV Navigation Drawer
                    TvNavigationDrawerOverlay(
                        visible = menuOpen && !isFullscreen,
                        activeDestination = destination,
                        canGoBack = webCanGoBack,
                        isOnline = isOnline,
                        onDismiss = { isMenuOpen.value = false },
                        onHomeClick = {
                            isMenuOpen.value = false
                            currentDestination.value = TvDestination.HOME
                        },
                        onReloadClick = {
                            isMenuOpen.value = false
                            reloadWebsite()
                        },
                        onBackClick = {
                            isMenuOpen.value = false
                            handleLogicalBack()
                        },
                        onWebsiteHomeClick = {
                            isMenuOpen.value = false
                            openWebsiteHome()
                        },
                        onSettingsClick = {
                            isMenuOpen.value = false
                            currentDestination.value = TvDestination.SETTINGS
                        },
                        onInfoClick = {
                            isMenuOpen.value = false
                            currentDestination.value = TvDestination.INFO
                        },
                        onExitClick = {
                            isMenuOpen.value = false
                            showExitDialog.value = true
                        },
                    )

                    // Clear session confirmation dialog
                    if (clearDialog) {
                        TvConfirmDialog(
                            title = stringResource(R.string.dialog_clear_title),
                            description = stringResource(R.string.dialog_clear_desc),
                            confirmText = stringResource(R.string.dialog_clear_confirm),
                            cancelText = stringResource(R.string.dialog_cancel),
                            confirmIcon = Icons.Filled.DeleteSweep,
                            onConfirm = {
                                showClearSessionDialog.value = false
                                lifecycleScope.launch {
                                    settingsRepository.clearSessionData(webView)
                                    canGoBack.value = false
                                    hasLoadedOnce.value = false
                                    showOsd(
                                        getString(R.string.settings_clear_session_done),
                                        Icons.Filled.DeleteSweep,
                                    )
                                }
                            },
                            onDismiss = { showClearSessionDialog.value = false },
                            confirmTestTag = "confirm_clear_session",
                            cancelTestTag = "cancel_clear_session",
                        )
                    }

                    // Exit confirmation dialog
                    if (exitDialog) {
                        TvConfirmDialog(
                            title = stringResource(R.string.dialog_exit_title),
                            description = stringResource(R.string.dialog_exit_desc),
                            confirmText = stringResource(R.string.dialog_exit_confirm),
                            cancelText = stringResource(R.string.dialog_cancel),
                            confirmIcon = Icons.AutoMirrored.Filled.ExitToApp,
                            onConfirm = {
                                showExitDialog.value = false
                                CookieManager.getInstance().flush()
                                fullscreenManager.saveCurrentResumePosition()
                                finish()
                            },
                            onDismiss = { showExitDialog.value = false },
                            confirmTestTag = "confirm_exit",
                            cancelTestTag = "cancel_exit",
                        )
                    }

                    // High-contrast TV OSD toast (media & volume)
                    TvOsdBanner(
                        message = toastText,
                        icon = toastIcon,
                        volumePercent = toastVolume,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(24.dp),
                    )
                }
            }
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_MENU -> {
                    if (!fullscreenManager.isFullscreen.value) {
                        isMenuOpen.value = !isMenuOpen.value
                        return true
                    } else {
                        pingFullscreenControls()
                        return true
                    }
                }

                KeyEvent.KEYCODE_BACK -> {
                    handleLogicalBack()
                    return true
                }

                KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> {
                    triggerPlayPause()
                    return true
                }

                KeyEvent.KEYCODE_MEDIA_PLAY -> {
                    fullscreenManager.setPlaying(true) { result ->
                        val msg = if (result == "PLAYING") getString(R.string.video_osd_playing) else getString(R.string.video_osd_no_video)
                        showOsd(msg, Icons.Filled.PlayArrow)
                    }
                    pingFullscreenControls()
                    return true
                }

                KeyEvent.KEYCODE_MEDIA_PAUSE -> {
                    fullscreenManager.setPlaying(false) { result ->
                        val msg = if (result == "PAUSED") getString(R.string.video_osd_paused) else getString(R.string.video_osd_no_video)
                        showOsd(msg, Icons.Filled.Pause)
                    }
                    pingFullscreenControls()
                    return true
                }

                KeyEvent.KEYCODE_MEDIA_FAST_FORWARD -> {
                    triggerSeek(10)
                    return true
                }

                KeyEvent.KEYCODE_MEDIA_REWIND -> {
                    triggerSeek(-10)
                    return true
                }

                KeyEvent.KEYCODE_VOLUME_UP -> {
                    adjustMediaVolume(AudioManager.ADJUST_RAISE)
                    return true
                }

                KeyEvent.KEYCODE_VOLUME_DOWN -> {
                    adjustMediaVolume(AudioManager.ADJUST_LOWER)
                    return true
                }

                KeyEvent.KEYCODE_VOLUME_MUTE -> {
                    adjustMediaVolume(AudioManager.ADJUST_TOGGLE_MUTE)
                    return true
                }

                KeyEvent.KEYCODE_DPAD_CENTER,
                KeyEvent.KEYCODE_ENTER,
                KeyEvent.KEYCODE_DPAD_UP,
                KeyEvent.KEYCODE_DPAD_DOWN,
                KeyEvent.KEYCODE_DPAD_LEFT,
                KeyEvent.KEYCODE_DPAD_RIGHT -> {
                    if (fullscreenManager.isFullscreen.value) {
                        pingFullscreenControls()
                    }
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }

    private fun handleLogicalBack() {
        when {
            fullscreenManager.isFullscreen.value -> {
                fullscreenManager.exitFullscreen()
                showFullscreenControls.value = false
            }

            showExitDialog.value -> showExitDialog.value = false
            showClearSessionDialog.value -> showClearSessionDialog.value = false
            isMenuOpen.value -> isMenuOpen.value = false
            currentDestination.value == TvDestination.SETTINGS ||
                currentDestination.value == TvDestination.INFO -> {
                currentDestination.value = TvDestination.HOME
            }

            currentDestination.value == TvDestination.WEBVIEW -> {
                val view = webView
                if (view != null && view.canGoBack()) {
                    currentWebError.value = null
                    view.goBack()
                } else {
                    isMenuOpen.value = true
                }
            }

            else -> showExitDialog.value = true
        }
    }

    private fun openWebsiteHome() {
        currentDestination.value = TvDestination.WEBVIEW
        currentWebError.value = null
        loadWebsiteUrl(TvConstants.SOURCE_URL)
    }

    private fun reloadWebsite() {
        currentDestination.value = TvDestination.WEBVIEW
        currentWebError.value = null
        if (!networkMonitor.refreshNow()) {
            currentWebError.value = WebLoadError.Network(
                code = -1,
                description = getString(R.string.error_offline_desc),
                failingUrl = webView?.url ?: TvConstants.SOURCE_URL,
            )
            return
        }
        val view = webView
        if (view != null && hasLoadedOnce.value) {
            view.reload()
        } else {
            loadWebsiteUrl(TvConstants.SOURCE_URL)
        }
    }

    private fun loadWebsiteUrl(url: String) {
        if (!TvUrlSecurity.isAllowedNavigationUrl(url)) {
            showOsd(getString(R.string.error_blocked_domain), Icons.Filled.Security)
            return
        }
        val active = webView
        if (active != null) {
            pendingUrl.value = null
            hasLoadedOnce.value = true
            active.post { active.loadUrl(url) }
        } else {
            // Queue URL so AndroidView factory loads it as soon as WebView is created
            pendingUrl.value = url
        }
    }

    private fun handleRenderProcessGone() {
        runOnUiThread {
            val deadWebView = webView
            webView = null
            deadWebView?.apply {
                (parent as? ViewGroup)?.removeView(this)
                destroy()
            }
            if (fullscreenManager.isFullscreen.value) {
                fullscreenManager.exitFullscreen()
                showFullscreenControls.value = false
            }
            hasLoadedOnce.value = false
            pendingUrl.value = null
            webViewGeneration.value += 1
            currentWebError.value = WebLoadError.Network(
                code = -2,
                description = "Renderer WebView dihentikan sistem. Tekan Muat Ulang untuk memulihkan tampilan.",
                failingUrl = TvConstants.SOURCE_URL,
            )
        }
    }

    private fun triggerPlayPause() {
        fullscreenManager.togglePlayPause { result ->
            when (result) {
                "PLAYING" -> showOsd(getString(R.string.video_osd_playing), Icons.Filled.PlayArrow)
                "PAUSED" -> showOsd(getString(R.string.video_osd_paused), Icons.Filled.Pause)
                else -> showOsd(getString(R.string.video_osd_no_video), Icons.Filled.Pause)
            }
        }
        pingFullscreenControls()
    }

    private fun triggerSeek(deltaSeconds: Int) {
        fullscreenManager.seekBy(deltaSeconds) { ok ->
            if (ok) {
                val msg = if (deltaSeconds > 0) {
                    getString(R.string.video_osd_forward)
                } else {
                    getString(R.string.video_osd_rewind)
                }
                val icon = if (deltaSeconds > 0) Icons.Filled.FastForward else Icons.Filled.FastRewind
                showOsd(msg, icon)
            } else {
                showOsd(getString(R.string.video_osd_no_video), Icons.Filled.Pause)
            }
        }
        pingFullscreenControls()
    }

    private fun adjustMediaVolume(direction: Int) {
        audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, direction, 0)
        val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val percent = ((current.toFloat() / max.toFloat()) * 100f).toInt().coerceIn(0, 100)
        showOsd(
            message = "Volume $percent%",
            icon = Icons.AutoMirrored.Filled.VolumeUp,
            volumePercent = percent,
        )
    }

    private fun showOsd(
        message: String,
        icon: ImageVector,
        volumePercent: Int? = null,
    ) {
        val currentId = ++osdHideJobId
        osdMessage.value = message
        osdIcon.value = icon
        osdVolumePercent.value = volumePercent
        lifecycleScope.launch {
            delay(2200L)
            if (osdHideJobId == currentId) {
                osdMessage.value = null
                osdIcon.value = null
                osdVolumePercent.value = null
            }
        }
    }

    private fun pingFullscreenControls() {
        if (!fullscreenManager.isFullscreen.value) return
        val currentId = ++fsControlsHideId
        showFullscreenControls.value = true
        lifecycleScope.launch {
            delay(4000L)
            if (fsControlsHideId == currentId) {
                showFullscreenControls.value = false
            }
        }
    }

    override fun onPause() {
        super.onPause()
        CookieManager.getInstance().flush()
        fullscreenManager.saveCurrentResumePosition()
        webView?.onPause()
    }

    override fun onResume() {
        super.onResume()
        webView?.onResume()
    }

    override fun onStop() {
        super.onStop()
        CookieManager.getInstance().flush()
    }

    override fun onDestroy() {
        networkMonitor.stop()
        fullscreenManager.release()
        webView?.apply {
            stopLoading()
            (parent as? ViewGroup)?.removeView(this)
            destroy()
        }
        webView = null
        super.onDestroy()
    }
}

@Composable
private fun TvFloatingMenuChip(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = TvSurface.copy(alpha = 0.86f),
        border = BorderStroke(1.dp, TvBorderSubtle),
        modifier = Modifier.testTag("floating_menu_chip"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Menu,
                contentDescription = stringResource(R.string.menu_open_label),
                tint = TvAmberFocus,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = stringResource(R.string.menu_open_label),
                style = MaterialTheme.typography.labelLarge,
                color = TvTextPrimary,
            )
        }
    }
}
