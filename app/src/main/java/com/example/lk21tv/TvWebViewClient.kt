package com.example.lk21tv

import android.graphics.Bitmap
import android.net.Uri
import android.net.http.SslError
import android.os.Build
import android.webkit.RenderProcessGoneDetail
import android.webkit.SslErrorHandler
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.annotation.RequiresApi
import java.util.Locale

sealed interface WebLoadError {
    data class Network(val code: Int, val description: String, val failingUrl: String) : WebLoadError
    data class Ssl(val failingUrl: String) : WebLoadError
    data class Http(val statusCode: Int, val failingUrl: String) : WebLoadError
}

object TvUrlSecurity {
    private val blockedSchemes = setOf(
        "javascript",
        "file",
        "content",
        "data",
        "vbscript",
        "intent",
        "tel",
        "sms",
        "mailto",
        "market",
    )

    fun isDangerousScheme(uri: Uri): Boolean {
        val scheme = uri.scheme?.lowercase(Locale.ROOT) ?: return true
        return scheme in blockedSchemes
    }

    fun isHttps(uri: Uri): Boolean =
        uri.scheme?.equals("https", ignoreCase = true) == true

    fun isAllowedHost(host: String?): Boolean {
        if (host.isNullOrBlank()) return false
        val normalized = host.lowercase(Locale.ROOT).trimEnd('.')
        return normalized == TvConstants.ALLOWED_ROOT_DOMAIN ||
            normalized.endsWith(".${TvConstants.ALLOWED_ROOT_DOMAIN}")
    }

    fun isAllowedNavigationUrl(rawUrl: String?): Boolean {
        if (rawUrl.isNullOrBlank()) return false
        val uri = Uri.parse(rawUrl)
        if (isDangerousScheme(uri) || !isHttps(uri)) return false
        return isAllowedHost(uri.host)
    }
}

class TvWebViewClient(
    private val onPageStartedCallback: (url: String) -> Unit,
    private val onPageFinishedCallback: (url: String, canGoBack: Boolean, canGoForward: Boolean) -> Unit,
    private val onErrorCallback: (WebLoadError) -> Unit,
    private val onBlockedNavigationCallback: (String) -> Unit,
    private val onRenderProcessGoneCallback: () -> Unit = {},
) : WebViewClient() {

    override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
        val uri = request?.url ?: return true
        if (TvUrlSecurity.isDangerousScheme(uri)) {
            onBlockedNavigationCallback(uri.toString())
            return true
        }
        if (!TvUrlSecurity.isHttps(uri)) {
            onBlockedNavigationCallback(uri.toString())
            return true
        }
        if (request.isForMainFrame && !TvUrlSecurity.isAllowedHost(uri.host)) {
            onBlockedNavigationCallback(uri.toString())
            return true
        }
        return false
    }

    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
        super.onPageStarted(view, url, favicon)
        if (!url.isNullOrBlank() && TvUrlSecurity.isAllowedNavigationUrl(url)) {
            onPageStartedCallback(url)
        }
    }

    override fun onPageFinished(view: WebView?, url: String?) {
        super.onPageFinished(view, url)
        val currentUrl = url ?: view?.url ?: TvConstants.SOURCE_URL
        onPageFinishedCallback(
            currentUrl,
            view?.canGoBack() == true,
            view?.canGoForward() == true,
        )
        // Enhance D-Pad focus visibility on web elements without exposing any JS bridge
        view?.evaluateJavascript(
            """
            (function() {
                if (document.getElementById('lk21_tv_focus_style')) return;
                var style = document.createElement('style');
                style.id = 'lk21_tv_focus_style';
                style.innerHTML = 'a:focus, button:focus, [tabindex]:focus, input:focus, video:focus { outline: 3px solid #FFB703 !important; outline-offset: 2px !important; border-radius: 6px !important; box-shadow: 0 0 0 5px rgba(255,183,3,0.35) !important; }';
                document.head && document.head.appendChild(style);
            })();
            """.trimIndent(),
            null,
        )
    }

    override fun onReceivedError(
        view: WebView?,
        request: WebResourceRequest?,
        error: WebResourceError?,
    ) {
        super.onReceivedError(view, request, error)
        if (request?.isForMainFrame == true) {
            onErrorCallback(
                WebLoadError.Network(
                    code = error?.errorCode ?: -1,
                    description = error?.description?.toString().orEmpty(),
                    failingUrl = request.url?.toString().orEmpty(),
                )
            )
        }
    }

    override fun onReceivedHttpError(
        view: WebView?,
        request: WebResourceRequest?,
        errorResponse: WebResourceResponse?,
    ) {
        super.onReceivedHttpError(view, request, errorResponse)
        val statusCode = errorResponse?.statusCode ?: 0
        if (request?.isForMainFrame == true && statusCode >= 400) {
            onErrorCallback(
                WebLoadError.Http(
                    statusCode = statusCode,
                    failingUrl = request.url?.toString().orEmpty(),
                )
            )
        }
    }

    override fun onReceivedSslError(
        view: WebView?,
        handler: SslErrorHandler?,
        error: SslError?,
    ) {
        // Security requirement: NEVER bypass SSL certificate validation.
        handler?.cancel()
        onErrorCallback(WebLoadError.Ssl(failingUrl = error?.url.orEmpty()))
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onRenderProcessGone(
        view: WebView?,
        detail: RenderProcessGoneDetail?,
    ): Boolean {
        onRenderProcessGoneCallback()
        return true
    }
}
