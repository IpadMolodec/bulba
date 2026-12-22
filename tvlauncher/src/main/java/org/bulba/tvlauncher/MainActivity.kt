package org.bulba.tvlauncher

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private data class TvApp(val name: String, val pkg: String, val color: String, val glyph: String)
    private val apps = listOf(
        TvApp("YouTube", "com.google.android.youtube.tv", "#E53935", "▶"),
        TvApp("Netflix", "com.netflix.ninja", "#B20710", "N"),
        TvApp("Prime Video", "com.amazon.amazonvideo.livingroom", "#1687D9", "prime"),
        TvApp("Plex", "com.plexapp.android", "#D6A52A", "P"),
        TvApp("Настройки", "com.android.tv.settings", "#52677D", "⚙")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        buildHome()
    }

    private fun buildHome() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(54), dp(32), dp(54), dp(28))
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(17, 25, 34), Color.rgb(7, 12, 19)))
        }
        val header = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        header.addView(TextView(this).apply {
            text = "BULBA"; setTextColor(Color.WHITE); textSize = 23f
            setTypeface(null, Typeface.BOLD); letterSpacing = .16f
        }, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(TextView(this).apply {
            text = SimpleDateFormat("EEE, d MMM   HH:mm", Locale.getDefault()).format(Date())
            setTextColor(0xFFB8C2CC.toInt()); textSize = 15f
        })
        root.addView(header)
        root.addView(TextView(this).apply {
            text = "Добрый вечер"; setTextColor(Color.WHITE); textSize = 34f
            setTypeface(null, Typeface.BOLD); setPadding(0, dp(48), 0, dp(8))
        })
        root.addView(TextView(this).apply {
            text = "Что будем смотреть?"; setTextColor(0xFF9BA8B5.toInt()); textSize = 17f
        })
        root.addView(TextView(this).apply {
            text = "ПРИЛОЖЕНИЯ"; setTextColor(0xFF9BA8B5.toInt()); textSize = 12f
            letterSpacing = .14f; setPadding(0, dp(42), 0, dp(14))
        })
        val rail = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        apps.forEachIndexed { index, app -> rail.addView(appTile(app, index)) }
        root.addView(rail)
        root.addView(TextView(this).apply {
            text = "◀  ▶  Навигация     OK  Открыть"
            setTextColor(0xFF687785.toInt()); textSize = 12f; setPadding(0, dp(38), 0, 0)
        })
        setContentView(root)
        rail.getChildAt(0)?.requestFocus()
    }

    private fun appTile(app: TvApp, index: Int): View {
        val tile = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
            isFocusable = true; isFocusableInTouchMode = true
            setPadding(dp(12), dp(15), dp(12), dp(12))
            background = tileBackground(false)
            setOnFocusChangeListener { v, focused ->
                v.background = tileBackground(focused)
                v.scaleX = if (focused) 1.07f else 1f
                v.scaleY = if (focused) 1.07f else 1f
            }
            setOnClickListener { launch(app) }
        }
        tile.addView(TextView(this).apply {
            text = app.glyph; textSize = if (app.glyph.length > 2) 22f else 34f
            setTextColor(Color.WHITE); gravity = Gravity.CENTER; typeface = Typeface.DEFAULT_BOLD
            background = GradientDrawable().apply {
                setColor(Color.parseColor(app.color)); cornerRadius = dp(15).toFloat()
            }
        }, LinearLayout.LayoutParams(dp(82), dp(66)))
        tile.addView(TextView(this).apply {
            text = app.name; textSize = 12f; gravity = Gravity.CENTER
            setTextColor(Color.WHITE); maxLines = 1; setPadding(0, dp(10), 0, 0)
        })
        val lp = LinearLayout.LayoutParams(dp(122), dp(132))
        if (index > 0) lp.marginStart = dp(12)
        tile.layoutParams = lp
        return tile
    }

    private fun tileBackground(focused: Boolean) = GradientDrawable().apply {
        setColor(if (focused) 0xFF344454.toInt() else 0xFF1C2935.toInt())
        cornerRadius = dp(12).toFloat()
        if (focused) setStroke(dp(2), Color.WHITE)
    }

    private fun launch(app: TvApp) {
        val intent = packageManager.getLaunchIntentForPackage(app.pkg)
        if (intent != null) startActivity(intent)
        else Toast.makeText(this, "Приложение не установлено", Toast.LENGTH_SHORT).show()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_HOME) return true
        return super.onKeyDown(keyCode, event)
    }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
