package com.example.lk21tv

import android.os.Message
import android.view.View
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebView

class TvWebChromeClient(
    private val fullscreenManager: VideoFullscreenManager,
    private val onProgressChangedCallback: (Int) -> Unit,
    private val onTitleChangedCallback: (String) -> Unit,
) : WebChromeClient() {

    override fun onProgressChanged(view: WebView?, newProgress: Int) {
        super.onProgressChanged(view, newProgress)
        onProgressChangedCallback(newProgress.coerceIn(0, 100))
    }

    override fun onReceivedTitle(view: WebView?, title: String?) {
        super.onReceivedTitle(view, title)
        if (!title.isNullOrBlank()) {
            onTitleChangedCallback(title)
        }
    }

    override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
        if (view != null && callback != null) {
            fullscreenManager.enterFullscreen(view, callback)
        } else {
            super.onShowCustomView(view, callback)
        }
    }

    override fun onHideCustomView() {
        fullscreenManager.exitFullscreen()
    }

    override fun onCreateWindow(
        view: WebView?,
        isDialog: Boolean,
        isUserGesture: Boolean,
        resultMsg: Message?,
    ): Boolean {
        // Block untrusted popup windows to protect TV users from unwanted redirects
        return false
    }

    override fun onPermissionRequest(request: PermissionRequest?) {
        // Least privilege: deny camera, microphone, and unnecessary WebView hardware permissions
        request?.deny()
    }
}
