package com.kaunghtet.viveai

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ProgressBar
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Button
import android.view.Gravity
import android.view.WindowInsets
import android.os.Build
import android.graphics.Typeface
import android.content.Intent
import android.net.Uri

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private lateinit var progress: ProgressBar
    private val siteUrl = "https://vive-ai-myanmar-chat.kol714299.chatgpt.site/"
    private val siteHost = "vive-ai-myanmar-chat.kol714299.chatgpt.site"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(16, 23, 42)
        window.navigationBarColor = Color.rgb(16, 23, 42)

        val root = FrameLayout(this).apply { setBackgroundColor(Color.rgb(16, 23, 42)) }
        webView = WebView(this)
        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progressTintList = android.content.res.ColorStateList.valueOf(Color.rgb(88, 216, 232))
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(Color.rgb(42, 52, 78))
        }
        root.addView(webView, FrameLayout.LayoutParams(-1, -1))
        root.addView(progress, FrameLayout.LayoutParams(-1, 4, Gravity.TOP))
        setContentView(root)
        if (Build.VERSION.SDK_INT >= 35) {
            root.setOnApplyWindowInsetsListener { view, insets ->
                val bars = insets.getInsets(WindowInsets.Type.systemBars())
                view.setPadding(0, bars.top, 0, bars.bottom)
                insets
            }
        }

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            loadsImagesAutomatically = true
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            allowFileAccess = false
            allowContentAccess = false
            setSupportZoom(false)
        }
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, false)
        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                progress.progress = newProgress
                progress.visibility = if (newProgress >= 100) View.GONE else View.VISIBLE
            }
        }
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val uri = request.url
                if (uri.scheme == "https" && uri.host == siteHost) return false
                if (uri.scheme == "http" || uri.scheme == "https") {
                    return try {
                        startActivity(Intent(Intent.ACTION_VIEW, uri))
                        true
                    } catch (_: Exception) {
                        false
                    }
                }
                return true
            }

            override fun onReceivedError(
                view: WebView,
                request: WebResourceRequest,
                error: android.webkit.WebResourceError
            ) {
                if (request.isForMainFrame) showError(root)
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                root.findViewWithTag<View>("offline-state")?.visibility = View.GONE
            }
        }
        webView.loadUrl(siteUrl)

    }

    private fun showError(root: FrameLayout) {
        if (root.findViewWithTag<View>("offline-state") != null) return
        val panel = android.widget.LinearLayout(this).apply {
            tag = "offline-state"
            orientation = android.widget.LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
            setBackgroundColor(Color.rgb(16, 23, 42))
        }
        val message = TextView(this).apply {
            text = "Vive AI ကိုဖွင့်မရပါ။ အင်တာနက်ချိတ်ဆက်မှုကိုစစ်ပြီး ပြန်စမ်းပါ။"
            setTextColor(Color.WHITE)
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }
        val retry = Button(this).apply {
            text = "ပြန်စမ်းမယ်"
            setOnClickListener { panel.visibility = View.GONE; webView.loadUrl(siteUrl) }
        }
        panel.addView(message)
        panel.addView(retry)
        root.addView(panel, FrameLayout.LayoutParams(-1, -1))
    }

    @Deprecated("Deprecated by Android; retained for older platform versions")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) webView.goBack() else super.onBackPressed()
    }

    override fun onDestroy() {
        if (::webView.isInitialized) {
            webView.stopLoading()
            webView.destroy()
        }
        super.onDestroy()
    }
}
