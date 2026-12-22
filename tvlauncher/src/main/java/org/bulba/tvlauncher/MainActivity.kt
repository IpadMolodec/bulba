package org.bulba.tvlauncher

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private data class TvApp(
        val title: String,
        val packageName: String,
        val activityName: String,
        val category: String,
        val icon: android.graphics.drawable.Drawable
    )

    private lateinit var appRail: LinearLayout
    private var firstResume = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        renderHome()
    }

    override fun onResume() {
        super.onResume()
        if (!firstResume && ::appRail.isInitialized) refreshApps()
        firstResume = false
    }

    private fun renderHome() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(52), dp(28), dp(52), dp(24))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(0xFF172431.toInt(), 0xFF080E16.toInt())
            )
            isFocusable = true
            isFocusableInTouchMode = true
        }

        val header = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        header.addView(TextView(this).apply {
            text = "BULBA"
            setTextColor(Color.WHITE)
            textSize = 23f
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            letterSpacing = 0.18f
        }, LinearLayout.LayoutParams(0, dp(42), 1f))
        header.addView(TextView(this).apply {
            text = SimpleDateFormat("EEE, d MMM  HH:mm", Locale.getDefault()).format(Date())
            setTextColor(0xFFB8C5D1.toInt())
            textSize = 15f
        })
        root.addView(header)

        root.addView(TextView(this).apply {
            text = "Добрый вечер"
            setTextColor(Color.WHITE)
            textSize = 34f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(38), 0, dp(6))
        })
        root.addView(TextView(this).apply {
            text = "Что будем смотреть?"
            setTextColor(0xFFAAB7C4.toInt())
            textSize = 17f
        })
        root.addView(TextView(this).apply {
            text = "ПРИЛОЖЕНИЯ"
            setTextColor(0xFF8D9BA9.toInt())
            textSize = 12f
            letterSpacing = 0.15f
            setPadding(0, dp(34), 0, dp(14))
        })

        val scroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            isFocusable = false
            descendantFocusability = android.view.ViewGroup.FOCUS_AFTER_DESCENDANTS
        }
        appRail = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        scroll.addView(appRail)
        root.addView(scroll, LinearLayout.LayoutParams(-1, dp(154)))

        root.addView(TextView(this).apply {
            text = "← →  Перемещение     OK  Открыть"
            setTextColor(0xFF718090.toInt())
            textSize = 12f
            setPadding(0, dp(22), 0, 0)
        })

        setContentView(root)
        refreshApps()
    }

    private fun refreshApps() {
        if (!::appRail.isInitialized) return
        appRail.removeAllViews()
        val apps = try {
            findApps()
        } catch (_: Exception) {
            emptyList()
        }

        if (apps.isEmpty()) {
            appRail.addView(TextView(this).apply {
                text = "Приложения не найдены"
                setTextColor(Color.WHITE)
                textSize = 16f
                gravity = Gravity.CENTER_VERTICAL
            }, LinearLayout.LayoutParams(-1, dp(120)))
            return
        }

        apps.forEachIndexed { index, app ->
            appRail.addView(createAppCard(app), LinearLayout.LayoutParams(dp(126), dp(138)).apply {
                if (index > 0) marginStart = dp(14)
            })
        }
        appRail.post {
            if (appRail.childCount > 0 && currentFocus == null) {
                appRail.getChildAt(0)?.requestFocus()
            }
        }
    }

    private fun findApps(): List<TvApp> {
        val queries = listOf(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER),
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        )
        val found = LinkedHashMap<String, TvApp>()
        for (query in queries) {
            val matches: List<ResolveInfo> = packageManager.queryIntentActivities(query, PackageManager.MATCH_DEFAULT_ONLY)
            for (info in matches) {
                val activity = info.activityInfo ?: continue
                if (!activity.exported || activity.packageName == packageName) continue
                val key = "${activity.packageName}/${activity.name}"
                if (found.containsKey(key)) continue
                val title = info.loadLabel(packageManager)?.toString()?.trim().orEmpty()
                if (title.isEmpty()) continue
                val category = if (query.hasCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)) {
                    Intent.CATEGORY_LEANBACK_LAUNCHER
                } else {
                    Intent.CATEGORY_LAUNCHER
                }
                found[key] = TvApp(title, activity.packageName, activity.name, category, info.loadIcon(packageManager))
            }
        }
        return found.values.sortedBy { it.title.lowercase(Locale.getDefault()) }
    }

    private fun createAppCard(app: TvApp): View {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            isFocusable = true
            isFocusableInTouchMode = true
            background = cardBackground(false)
            setPadding(dp(10), dp(12), dp(10), dp(10))
            setOnFocusChangeListener { view, focused ->
                view.background = cardBackground(focused)
                view.animate().scaleX(if (focused) 1.06f else 1f)
                    .scaleY(if (focused) 1.06f else 1f).setDuration(140).start()
            }
            setOnClickListener {
                try {
                    val launch = packageManager.getLaunchIntentForPackage(app.packageName)
                        ?: Intent(Intent.ACTION_MAIN).apply {
                            component = android.content.ComponentName(app.packageName, app.activityName)
                            addCategory(app.category)
                        }
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(launch)
                } catch (_: Exception) {
                    Toast.makeText(this@MainActivity, "Не удалось запустить ${app.title}", Toast.LENGTH_SHORT).show()
                }
            }
            addView(ImageView(this@MainActivity).apply {
                setImageDrawable(app.icon)
                scaleType = ImageView.ScaleType.FIT_CENTER
                contentDescription = app.title
            }, LinearLayout.LayoutParams(dp(78), dp(68)))
            addView(TextView(this@MainActivity).apply {
                text = app.title
                setTextColor(Color.WHITE)
                textSize = 12f
                gravity = Gravity.CENTER
                maxLines = 2
                setPadding(0, dp(8), 0, 0)
            }, LinearLayout.LayoutParams(-1, dp(36)))
        }
    }

    private fun cardBackground(focused: Boolean) = GradientDrawable().apply {
        setColor(if (focused) 0xFF40566A.toInt() else 0xFF202F3D.toInt())
        cornerRadius = dp(13).toFloat()
        if (focused) setStroke(dp(2), Color.WHITE)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
