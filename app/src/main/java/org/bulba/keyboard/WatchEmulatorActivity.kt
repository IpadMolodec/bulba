package org.bulba.keyboard

import android.app.Activity
import android.graphics.Color
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast

/**
 * Hosts the community CMF Watch 3 Pro browser emulator.
 *
 * The stock firmware is provided by the emulator project at runtime; this app
 * does not redistribute Nothing/CMF firmware binaries.
 */
class WatchEmulatorActivity : Activity() {
    private lateinit var webView: WebView
    private lateinit var progress: ProgressBar
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(15, 15, 15))
        }
        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            setPadding(12, 8, 12, 8)
        }
        toolbar.addView(Button(this).apply {
            text = "Назад"
            setOnClickListener { finish() }
        })
        toolbar.addView(TextView(this).apply {
            text = "  CMF Watch 3 Pro"
            textSize = 18f
            setTextColor(Color.WHITE)
        }, LinearLayout.LayoutParams(0, -2, 1f))
        toolbar.addView(Button(this).apply {
            text = "Браузер"
            setOnClickListener {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(EMULATOR_URL)))
            }
        })
        root.addView(toolbar, LinearLayout.LayoutParams(-1, -2))

        status = TextView(this).apply {
            text = "Загрузка эмулятора и виртуальной прошивки…"
            textSize = 12f
            setTextColor(Color.LTGRAY)
            setPadding(16, 4, 16, 8)
        }
        root.addView(status, LinearLayout.LayoutParams(-1, -2))

        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal)
        progress.isIndeterminate = true
        root.addView(progress, LinearLayout.LayoutParams(-1, 3))

        webView = WebView(this).apply {
            setBackgroundColor(Color.rgb(15, 15, 15))
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.loadsImagesAutomatically = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.setSupportMultipleWindows(false)
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    val uri = request?.url ?: return false
                    if (uri.scheme == "https" && uri.host == "cmf.arnv.dev") return false
                    startActivity(Intent(Intent.ACTION_VIEW, uri))
                    return true
                }

                override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                    progress.setVisibility(View.VISIBLE)
                    status.text = "Подключение к CMF Watch Utils…"
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    progress.setVisibility(View.GONE)
                    status.text = "Страница загружена. Если часы не запускаются, открой в Chrome через кнопку «Браузер»."
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: android.webkit.WebResourceError?
                ) {
                    if (request?.isForMainFrame == true) {
                        progress.setVisibility(View.GONE)
                        status.text = "Не удалось загрузить эмулятор. Проверь интернет и обнови страницу."
                        Toast.makeText(this@WatchEmulatorActivity, "Ошибка загрузки эмулятора", Toast.LENGTH_LONG).show()
                    }
                }
            }
            loadUrl(EMULATOR_URL)
        }
        root.addView(webView, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        if (::webView.isInitialized) {
            webView.stopLoading()
            webView.destroy()
        }
        super.onDestroy()
    }

    companion object {
        private const val EMULATOR_URL = "https://cmf.arnv.dev/emulator/watch-pro-3/"
    }
}