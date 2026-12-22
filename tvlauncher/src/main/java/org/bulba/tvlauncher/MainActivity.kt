package org.bulba.tvlauncher

import android.app.Activity
import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private data class TvApp(val name: String, val packageName: String, val launchIntent: Intent, val icon: android.graphics.drawable.Drawable)
    private lateinit var rail: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        buildHome()
    }

    override fun onResume() {
        super.onResume()
        if (::rail.isInitialized) populateApps()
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
        val scroller = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            isFocusable = false
        }
        rail = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        scroller.addView(rail)
        root.addView(scroller)
        root.addView(TextView(this).apply {
            text = "◀  ▶  Навигация     OK  Открыть"
            setTextColor(0xFF687785.toInt()); textSize = 12f; setPadding(0, dp(38), 0, 0)
        })
        setContentView(root)
        populateApps()
    }

    private fun populateApps() {
        rail.removeAllViews()
        val apps = discoverApps()
        if (apps.isEmpty()) {
            rail.addView(TextView(this).apply {
                text = "Нет доступных приложений"; setTextColor(Color.LTGRAY); textSize = 16f
            })
            return
        }
        apps.forEachIndexed { index, app -> rail.addView(appTile(app, index)) }
        rail.getChildAt(0)?.requestFocus()
    }

    private fun discoverApps(): List<TvApp> {
        val leanback = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        val regular = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val found = LinkedHashMap<String, TvApp>()
        fun collect(query: Intent) {
            val matches: List<ResolveInfo> = packageManager.queryIntentActivities(query, 0)
            matches.forEach { info ->
                val activityInfo = info.activityInfo ?: return@forEach
                val pkg = activityInfo.packageName
                if (pkg == packageName || found.containsKey(pkg)) return@forEach
                val launch = packageManager.getLaunchIntentForPackage(pkg) ?: return@forEach
                val label = info.loadLabel(packageManager)?.toString()?.trim().orEmpty()
                if (label.isNotEmpty()) found[pkg] = TvApp(label, pkg, launch, info.loadIcon(packageManager))
            }
        }
        collect(leanback)
        collect(regular)
        return found.values.sortedBy { it.name.lowercase(Locale.getDefault()) }
    }

    private fun appTile(app: TvApp, index: Int): View {
        val tile = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
            isFocusable = true; isFocusableInTouchMode = true
            setPadding(dp(12), dp(15), dp(12), dp(12))
            background = tileBackground(false)
            setOnFocusChangeListener { v, focused ->
                v.background = tileBackground(focused)
                v.animate().scaleX(if (focused) 1.07f else 1f).scaleY(if (focused) 1.07f else 1f)
                    .setDuration(130).start()
            }
            setOnClickListener {
                try { startActivity(app.launchIntent) }
                catch (_: Exception) { Toast.makeText(this@MainActivity, "Не удалось открыть приложение", Toast.LENGTH_SHORT).show() }
            }
        }
        tile.addView(ImageView(this).apply {
            setImageDrawable(app.icon)
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = app.name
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

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_HOME) return true
        return super.onKeyDown(keyCode, event)
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
