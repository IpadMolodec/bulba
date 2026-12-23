package org.bulba.keyboard

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.io.IOException
import java.net.URLConnection

/**
 * Runs the bundled CMF Watch 3 Pro QEMU-WASM browser build from APK assets.
 * Stock firmware and flash fixtures are deliberately not redistributed.
 */
class WatchEmulatorActivity : Activity() {
    private lateinit var webView: WebView
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(15, 15, 15))
        }
        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(12, 8, 12, 8)
        }
        toolbar.addView(Button(this).apply {
            text = "Назад"
            setOnClickListener { finish() }
        })
        toolbar.addView(TextView(this).apply {
            text = "  CMF Watch 3 Pro · WASM"
            textSize = 16f
            setTextColor(Color.WHITE)
        }, LinearLayout.LayoutParams(0, -2, 1f))
        root.addView(toolbar, LinearLayout.LayoutParams(-1, -2))

        status = TextView(this).apply {
            text = "Запуск встроенного эмулятора…"
            textSize = 12f
            setTextColor(Color.LTGRAY)
            setPadding(16, 4, 16, 8)
        }
        root.addView(status, LinearLayout.LayoutParams(-1, -2))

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
            settings.allowFileAccessFromFileURLs = false
            settings.allowUniversalAccessFromFileURLs = false
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(
                    view: WebView?,
                    request: WebResourceRequest?
                ): WebResourceResponse? {
                    val uri = request?.url ?: return null
                    if (uri.scheme != "https" || uri.host != APP_ASSET_HOST) return null
                    val prefix = "/cmf-emulator/"
                    if (!uri.path.orEmpty().startsWith(prefix)) return notFound()
                    val relative = uri.path!!.removePrefix("/")
                    if (relative.split('/').any { it == ".." || it.isEmpty() }) return notFound()
                    return try {
                        val stream = assets.open(relative)
                        val mime = when (relative.substringAfterLast('.', "").lowercase()) {
                            "html" -> "text/html"
                            "js", "mjs" -> "text/javascript"
                            "css" -> "text/css"
                            "wasm" -> "application/wasm"
                            "json", "map" -> "application/json"
                            "svg" -> "image/svg+xml"
                            "png" -> "image/png"
                            "webp" -> "image/webp"
                            "jpg", "jpeg" -> "image/jpeg"
                            "bin", "zip" -> "application/octet-stream"
                            else -> URLConnection.guessContentTypeFromName(relative) ?: "application/octet-stream"
                        }
                        WebResourceResponse(mime, "UTF-8", 200, "OK", isolationHeaders(), stream)
                    } catch (_: IOException) {
                        notFound()
                    }
                }

                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    val uri = request?.url ?: return false
                    if (uri.scheme == "https" && uri.host == APP_ASSET_HOST) return false
                    startActivity(Intent(Intent.ACTION_VIEW, uri))
                    return true
                }

                override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                    status.text = "Загружается локальный QEMU-WASM…"
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    status.text = "Движок встроен в APK. Для загрузки часов нужны совместимые файлы прошивки и flash."
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: android.webkit.WebResourceError?
                ) {
                    if (request?.isForMainFrame == true) {
                        status.text = "Не удалось открыть встроенный эмулятор. Проверь комплект APK."
                    }
                }
            }
            loadUrl(LOCAL_EMULATOR_URL)
        }
        root.addView(webView, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    private fun isolationHeaders(): Map<String, String> = mapOf(
        "Cross-Origin-Opener-Policy" to "same-origin",
        "Cross-Origin-Embedder-Policy" to "require-corp",
        "Cross-Origin-Resource-Policy" to "same-origin",
        "Cache-Control" to "no-store"
    )

    private fun notFound() = WebResourceResponse(
        "text/plain", "UTF-8", 404, "Not Found", isolationHeaders(), null
    )

    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) webView.goBack()
        else super.onBackPressed()
    }

    override fun onDestroy() {
        if (::webView.isInitialized) {
            webView.stopLoading()
            webView.destroy()
        }
        super.onDestroy()
    }

    companion object {
        private const val APP_ASSET_HOST = "appassets.androidplatform.net"
        private const val LOCAL_EMULATOR_URL =
            "https://appassets.androidplatform.net/cmf-emulator/emulator/watch-pro-3/index.html"
    }
}
