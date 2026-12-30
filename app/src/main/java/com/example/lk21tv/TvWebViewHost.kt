package com.example.lk21tv

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.os.Build
import android.view.View
import android.webkit.CookieManager
import android.webkit.WebSettings
import android.webkit.WebView
import com.example.BuildConfig

object TvWebViewFactory {

    @SuppressLint("SetJavaScriptEnabled")
    fun createConfiguredWebView(
        context: Context,
        settingsState: TvSettingsState,
        fullscreenManager: VideoFullscreenManager,
        onPageStarted: (String) -> Unit,
        onPageFinished: (url: String, canGoBack: Boolean, canGoForward: Boolean) -> Unit,
        onProgressChanged: (Int) -> Unit,
        onTitleChanged: (String) -> Unit,
        onError: (WebLoadError) -> Unit,
        onBlockedNavigation: (String) -> Unit,
        onRenderProcessGone: () -> Unit = {},
    ): WebView {
        // Security: disable WebView remote debugging in production/release builds
        WebView.setWebContentsDebuggingEnabled(BuildConfig.DEBUG)

        return WebView(context).apply {
            setBackgroundColor(AndroidColor.parseColor("#07090D"))
            isFocusable = true
            isFocusableInTouchMode = true
            overScrollMode = View.OVER_SCROLL_NEVER

            val targetWebView = this
            CookieManager.getInstance().apply {
                setAcceptCookie(true)
                setAcceptThirdPartyCookies(targetWebView, false)
            }

            settings.apply {
                // Core HTML5 & JS support required by the site
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = false
                mediaPlaybackRequiresUserGesture = false

                // Security hardening
                allowFileAccess = false
                allowContentAccess = false
                @Suppress("DEPRECATION")
                allowFileAccessFromFileURLs = false
                @Suppress("DEPRECATION")
                allowUniversalAccessFromFileURLs = false
                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                javaScriptCanOpenWindowsAutomatically = false
                setSupportMultipleWindows(false)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    safeBrowsingEnabled = true
                }

                // TV viewport & rendering optimization
                useWideViewPort = true
                loadWithOverviewMode = true
                setSupportZoom(false)
                builtInZoomControls = false
                displayZoomControls = false
                textZoom = 110

                // User settings
                loadsImagesAutomatically = settingsState.connectionQuality.loadsImages
                cacheMode = settingsState.cacheMode.webViewCacheMode
            }

            webViewClient = TvWebViewClient(
                onPageStartedCallback = onPageStarted,
                onPageFinishedCallback = onPageFinished,
                onErrorCallback = onError,
                onBlockedNavigationCallback = onBlockedNavigation,
                onRenderProcessGoneCallback = onRenderProcessGone,
            )

            webChromeClient = TvWebChromeClient(
                fullscreenManager = fullscreenManager,
                onProgressChangedCallback = onProgressChanged,
                onTitleChangedCallback = onTitleChanged,
            )

            fullscreenManager.attachWebView(this)
        }
    }

    fun applyDynamicSettings(webView: WebView, settingsState: TvSettingsState) {
        webView.settings.apply {
            loadsImagesAutomatically = settingsState.connectionQuality.loadsImages
            cacheMode = settingsState.cacheMode.webViewCacheMode
        }
    }

    fun resolveWebViewVersion(context: Context): String {
        return runCatching {
            val pkg = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WebView.getCurrentWebViewPackage()
            } else {
                null
            }
            pkg?.versionName ?: context.packageManager
                .getPackageInfo("com.google.android.webview", PackageManager.GET_META_DATA)
                .versionName
                ?: "Sistem"
        }.getOrDefault("Sistem")
    }
}
