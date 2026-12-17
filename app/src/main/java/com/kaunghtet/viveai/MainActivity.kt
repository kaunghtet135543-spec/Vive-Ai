package com.kaunghtet.viveai

import android.Manifest
import android.app.Activity
import android.content.ClipData
import android.content.pm.PackageManager
import android.provider.MediaStore
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import androidx.core.content.FileProvider
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import java.io.File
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

    private var fileCallback: ValueCallback<Array<Uri>>? = null
    private var captureUri: Uri? = null
    private var pendingMedia: PermissionRequest? = null
    private var pendingPermissions: List<String> = emptyList()
    private val fileRequest = 120
    private val mediaRequest = 121
    private val cameraRequest = 122
    private val downloadRequest = 123
    private var pendingHtml: String? = null

    private fun trusted(uri: Uri?): Boolean =
        uri?.scheme == "https" && uri.host == siteHost && (uri.port == -1 || uri.port == 443)

    private fun finishFile(uris: Array<Uri>?) {
        val callback = fileCallback
        fileCallback = null
        captureUri = null
        callback?.onReceiveValue(uris)
    }

    private fun openCamera() {
        try {
            val folder = File(cacheDir, "captures").apply { mkdirs() }
            folder.listFiles()?.filter { System.currentTimeMillis() - it.lastModified() > 86400000L }?.forEach { it.delete() }
            val file = File.createTempFile("vive_", ".jpg", folder)
            val uri = FileProvider.getUriForFile(this, "$packageName.capture", file)
            captureUri = uri
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
                putExtra(MediaStore.EXTRA_OUTPUT, uri)
                clipData = ClipData.newRawUri("capture", uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            }
            startActivityForResult(intent, fileRequest)
        } catch (_: Exception) {
            finishFile(null)
            android.widget.Toast.makeText(this, "ကင်မရာ ဖွင့်မရပါ။", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == downloadRequest) {
            val html = pendingHtml
            pendingHtml = null
            val target = data?.data
            if (resultCode == RESULT_OK && html != null && target?.scheme == "content") {
                Thread {
                    val ok = try {
                        contentResolver.openOutputStream(target, "wt")?.use { it.write(html.toByteArray(Charsets.UTF_8)); true } ?: false
                    } catch (_: Exception) { false }
                    runOnUiThread {
                        android.widget.Toast.makeText(this, if (ok) "HTML ဖိုင် သိမ်းပြီးပါပြီ။" else "HTML သိမ်းမရပါ။", android.widget.Toast.LENGTH_SHORT).show()
                    }
                }.start()
            }
            return
        }
        if (requestCode != fileRequest) return
        val captured = captureUri
        val uris = if (resultCode != RESULT_OK) null else if (captured != null) arrayOf(captured)
        else WebChromeClient.FileChooserParams.parseResult(resultCode, data)?.filter {
            it.scheme == "content" && it.authority != "$packageName.capture"
        }?.take(1)?.toTypedArray()?.takeIf { it.isNotEmpty() }
        finishFile(uris)
    }

    override fun onRequestPermissionsResult(code: Int, permissions: Array<out String>, results: IntArray) {
        super.onRequestPermissionsResult(code, permissions, results)
        when (code) {
            cameraRequest -> if (fileCallback != null) {
                if (checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) openCamera()
                else finishFile(null)
            }
            mediaRequest -> {
                val request = pendingMedia ?: return
                val resources = pendingPermissions
                pendingMedia = null
                pendingPermissions = emptyList()
                if (trusted(request.origin) && trusted(Uri.parse(webView.url ?: "")) &&
                    resources.all { checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED }) {
                    request.grant(request.resources.filter { it == PermissionRequest.RESOURCE_AUDIO_CAPTURE || it == PermissionRequest.RESOURCE_VIDEO_CAPTURE }.toTypedArray())
                } else request.deny()
            }
        }
    }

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
            allowContentAccess = true
            mediaPlaybackRequiresUserGesture = true
            setSupportZoom(false)
        }
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, false)
        webView.webChromeClient = object : WebChromeClient() {
            override fun onShowFileChooser(view: WebView, callback: ValueCallback<Array<Uri>>, params: FileChooserParams): Boolean {
                if (!trusted(Uri.parse(view.url ?: "")) || fileCallback != null || pendingMedia != null) {
                    callback.onReceiveValue(null)
                    return true
                }
                fileCallback = callback
                if (params.isCaptureEnabled && params.acceptTypes.any { it.startsWith("image/") }) {
                    if (checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) openCamera()
                    else requestPermissions(arrayOf(Manifest.permission.CAMERA), cameraRequest)
                } else {
                    try {
                        val types = params.acceptTypes.filter { it.contains("/") }
                        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                            addCategory(Intent.CATEGORY_OPENABLE)
                            type = when {
                                types.size == 1 -> types.first()
                                types.isNotEmpty() && types.all { it.startsWith("image/") } -> "image/*"
                                types.isNotEmpty() && types.all { it.startsWith("video/") } -> "video/*"
                                else -> "*/*"
                            }
                            if (types.size > 1) putExtra(Intent.EXTRA_MIME_TYPES, types.toTypedArray())
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        startActivityForResult(intent, fileRequest)
                    } catch (_: Exception) { finishFile(null) }
                }
                return true
            }

            override fun onPermissionRequest(request: PermissionRequest) {
                runOnUiThread {
                    if (!trusted(request.origin) || !trusted(Uri.parse(webView.url ?: "")) ||
                        pendingMedia != null || fileCallback != null || request.resources.isEmpty() ||
                        request.resources.any { it != PermissionRequest.RESOURCE_AUDIO_CAPTURE && it != PermissionRequest.RESOURCE_VIDEO_CAPTURE }) {
                        request.deny()
                        return@runOnUiThread
                    }
                    val required = request.resources.map {
                        if (it == PermissionRequest.RESOURCE_AUDIO_CAPTURE) Manifest.permission.RECORD_AUDIO else Manifest.permission.CAMERA
                    }.distinct()
                    val missing = required.filter { checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }
                    if (missing.isEmpty()) request.grant(request.resources)
                    else {
                        pendingMedia = request
                        pendingPermissions = required
                        requestPermissions(missing.toTypedArray(), mediaRequest)
                    }
                }
            }

            override fun onPermissionRequestCanceled(request: PermissionRequest) {
                if (pendingMedia === request) {
                    pendingMedia = null
                    pendingPermissions = emptyList()
                }
            }

            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                progress.progress = newProgress
                progress.visibility = if (newProgress >= 100) View.GONE else View.VISIBLE
            }
        }
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val uri = request.url
                if (trusted(uri)) return false
                if (uri.scheme == "http" || uri.scheme == "https") {
                    return try {
                        startActivity(Intent(Intent.ACTION_VIEW, uri))
                        true
                    } catch (_: Exception) {
                        true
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
        if (WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER)) {
            WebViewCompat.addWebMessageListener(
                webView, "ViveDownload", setOf("https://$siteHost")
            ) { view, message, sourceOrigin, isMainFrame, _ ->
                if (isMainFrame && trusted(sourceOrigin) && trusted(Uri.parse(view.url ?: "")) &&
                    pendingHtml == null && fileCallback == null && pendingMedia == null) {
                    val html = message.data
                    if (html != null && html.length in 1..1000000) {
                        pendingHtml = html
                        try {
                            startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                                addCategory(Intent.CATEGORY_OPENABLE)
                                type = "text/html"
                                putExtra(Intent.EXTRA_TITLE, "index.html")
                            }, downloadRequest)
                        } catch (_: Exception) {
                            pendingHtml = null
                            android.widget.Toast.makeText(this, "HTML သိမ်းမရပါ။", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    }
                }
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
        finishFile(null)
        pendingHtml = null
        pendingMedia?.deny()
        pendingMedia = null
        if (::webView.isInitialized) {
            webView.stopLoading()
            webView.destroy()
        }
        super.onDestroy()
    }
}

