package com.tvbrowser.app

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.os.Bundle
import android.os.SystemClock
import android.util.Patterns
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.max
import kotlin.math.min

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var urlInput: EditText
    private lateinit var progressBar: ProgressBar
    private lateinit var topBar: LinearLayout
    private lateinit var fullscreenContainer: FrameLayout
    private lateinit var cursorView: ImageView
    private lateinit var btnCursorMode: Button
    private lateinit var btnDesktopMode: Button

    private var customView: View? = null
    private var customViewCallback: WebChromeClient.CustomViewCallback? = null

    private var cursorModeEnabled = true
    private var desktopModeEnabled = true
    private var cursorX = 500f
    private var cursorY = 350f
    private val cursorStep = 38f

    private val defaultHomeUrl = "https://www.google.com"
    private val desktopUserAgent =
        "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        webView = findViewById(R.id.webView)
        urlInput = findViewById(R.id.urlInput)
        progressBar = findViewById(R.id.progressBar)
        topBar = findViewById(R.id.topBar)
        fullscreenContainer = findViewById(R.id.fullscreenContainer)
        cursorView = findViewById(R.id.cursorView)
        btnCursorMode = findViewById(R.id.btnCursorMode)
        btnDesktopMode = findViewById(R.id.btnDesktopMode)

        val btnBack: Button = findViewById(R.id.btnBack)
        val btnForward: Button = findViewById(R.id.btnForward)
        val btnReload: Button = findViewById(R.id.btnReload)
        val btnHome: Button = findViewById(R.id.btnHome)
        val btnGo: Button = findViewById(R.id.btnGo)

        setupWebView()

        btnBack.setOnClickListener {
            if (webView.canGoBack()) webView.goBack()
        }

        btnForward.setOnClickListener {
            if (webView.canGoForward()) webView.goForward()
        }

        btnReload.setOnClickListener {
            webView.reload()
        }

        btnHome.setOnClickListener {
            loadUrlOrSearch(defaultHomeUrl)
        }

        btnGo.setOnClickListener {
            loadUrlOrSearch(urlInput.text.toString())
            hideKeyboard()
        }

        btnCursorMode.setOnClickListener {
            cursorModeEnabled = !cursorModeEnabled
            updateCursorVisibility()
            val status = if (cursorModeEnabled) "Puntero virtual ACTIVADO (usa cruceta + OK)" else "Puntero virtual DESACTIVADO (scroll directo)"
            Toast.makeText(this, status, Toast.LENGTH_SHORT).show()
        }

        btnDesktopMode.setOnClickListener {
            desktopModeEnabled = !desktopModeEnabled
            applyUserAgent()
            webView.reload()
            btnDesktopMode.text = if (desktopModeEnabled) "PC: ON" else "PC: OFF"
        }

        urlInput.setOnEditorActionListener { _, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_GO ||
                actionId == EditorInfo.IME_ACTION_SEARCH ||
                (event != null && event.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN)
            ) {
                loadUrlOrSearch(urlInput.text.toString())
                hideKeyboard()
                webView.requestFocus()
                true
            } else {
                false
            }
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (customView != null) {
                    exitFullscreen()
                } else if (webView.canGoBack()) {
                    webView.goBack()
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })

        webView.post {
            cursorX = webView.width / 2f
            cursorY = webView.height / 2f
            updateCursorVisibility()
        }

        loadUrlOrSearch(defaultHomeUrl)
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        val settings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true
        settings.loadWithOverviewMode = true
        settings.useWideViewPort = true
        settings.builtInZoomControls = true
        settings.displayZoomControls = false
        settings.mediaPlaybackRequiresUserGesture = false
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE

        applyUserAgent()

        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true)

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                return false
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                progressBar.visibility = View.VISIBLE
                if (!urlInput.hasFocus() && url != null) {
                    urlInput.setText(url)
                }
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                progressBar.visibility = View.GONE
                if (!urlInput.hasFocus() && url != null) {
                    urlInput.setText(url)
                }
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                progressBar.progress = newProgress
                progressBar.visibility = if (newProgress < 100) View.VISIBLE else View.GONE
            }

            override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                if (customView != null) {
                    callback?.onCustomViewHidden()
                    return
                }
                customView = view
                customViewCallback = callback
                topBar.visibility = View.GONE
                webView.visibility = View.GONE
                cursorView.visibility = View.GONE
                fullscreenContainer.visibility = View.VISIBLE
                fullscreenContainer.addView(view)
            }

            override fun onHideCustomView() {
                exitFullscreen()
            }
        }
    }

    private fun exitFullscreen() {
        if (customView == null) return
        fullscreenContainer.removeView(customView)
        fullscreenContainer.visibility = View.GONE
        customView = null
        customViewCallback?.onCustomViewHidden()
        customViewCallback = null
        topBar.visibility = View.VISIBLE
        webView.visibility = View.VISIBLE
        updateCursorVisibility()
    }

    private fun applyUserAgent() {
        webView.settings.userAgentString = if (desktopModeEnabled) {
            desktopUserAgent
        } else {
            WebSettings.getDefaultUserAgent(this)
        }
    }

    private fun loadUrlOrSearch(rawInput: String) {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return

        val finalUrl = when {
            trimmed.startsWith("http://") || trimmed.startsWith("https://") -> trimmed
            Patterns.WEB_URL.matcher(trimmed).matches() && !trimmed.contains(" ") -> "https://$trimmed"
            else -> "https://www.google.com/search?q=${trimmed.replace(" ", "+")}"
        }
        webView.loadUrl(finalUrl)
    }

    private fun updateCursorVisibility() {
        if (cursorModeEnabled && webView.hasFocus() && customView == null) {
            cursorView.visibility = View.VISIBLE
            cursorView.x = cursorX
            cursorView.y = cursorY + topBar.height
            btnCursorMode.text = "Puntero: ON"
        } else {
            cursorView.visibility = View.GONE
            btnCursorMode.text = if (cursorModeEnabled) "Puntero: ON" else "Puntero: OFF"
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (cursorModeEnabled && webView.hasFocus() && customView == null) {
            if (event.action == KeyEvent.ACTION_DOWN) {
                when (event.keyCode) {
                    KeyEvent.KEYCODE_DPAD_UP -> {
                        if (cursorY <= 15f) {
                            // Subir a la barra superior si el puntero llega al borde superior
                            cursorView.visibility = View.GONE
                            urlInput.requestFocus()
                            return true
                        }
                        cursorY = max(0f, cursorY - cursorStep)
                        if (cursorY < 60f) webView.scrollBy(0, -120)
                        updateCursorVisibility()
                        return true
                    }
                    KeyEvent.KEYCODE_DPAD_DOWN -> {
                        val maxY = max(0f, (webView.height - cursorView.height).toFloat())
                        cursorY = min(maxY, cursorY + cursorStep)
                        if (cursorY > maxY - 60f) webView.scrollBy(0, 120)
                        updateCursorVisibility()
                        return true
                    }
                    KeyEvent.KEYCODE_DPAD_LEFT -> {
                        cursorX = max(0f, cursorX - cursorStep)
                        updateCursorVisibility()
                        return true
                    }
                    KeyEvent.KEYCODE_DPAD_RIGHT -> {
                        val maxX = max(0f, (webView.width - cursorView.width).toFloat())
                        cursorX = min(maxX, cursorX + cursorStep)
                        updateCursorVisibility()
                        return true
                    }
                    KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> {
                        simulateWebViewClick(cursorX + 8f, cursorY + 8f)
                        return true
                    }
                }
            }
        }
        val handled = super.dispatchKeyEvent(event)
        updateCursorVisibility()
        return handled
    }

    private fun simulateWebViewClick(x: Float, y: Float) {
        val downTime = SystemClock.uptimeMillis()
        val eventTime = SystemClock.uptimeMillis() + 40
        val downEvent = MotionEvent.obtain(downTime, eventTime, MotionEvent.ACTION_DOWN, x, y, 0)
        val upEvent = MotionEvent.obtain(downTime, eventTime + 40, MotionEvent.ACTION_UP, x, y, 0)
        webView.dispatchTouchEvent(downEvent)
        webView.dispatchTouchEvent(upEvent)
        downEvent.recycle()
        upEvent.recycle()
    }

    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(urlInput.windowToken, 0)
    }
}
