package org.bulba.keyboard

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("bulba", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        render()
    }

    private fun render() {
        val selected = prefs.getString("keyboard_style", "md3") ?: "md3"
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(24, 32, 24, 24)
            setBackgroundColor(0xFFF7F5FA.toInt())
        }
        root.addView(TextView(this).apply {
            text = "bulba"
            textSize = 32f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(0xFF201B24.toInt())
            gravity = Gravity.CENTER
        })
        root.addView(TextView(this).apply {
            text = "Клавиатура и эмулятор CMF Watch 3 Pro"
            textSize = 14f
            setTextColor(0xFF625D67.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 24)
        })

        root.addView(TextView(this).apply {
            text = "Стиль клавиатуры"
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(0xFF201B24.toInt())
        })
        listOf(
            Triple("md3", "Material You 3", "Мягкие формы и пастельные цвета"),
            Triple("nothing", "Nothing", "Чёрный, белый и красный акцент"),
            Triple("android12", "Android 12", "Светло-голубые системные оттенки")
        ).forEach { (id, title, subtitle) ->
            val active = selected == id
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(16, 13, 16, 13)
                background = GradientDrawable().apply {
                    setColor(if (active) 0xFFE8DEF8.toInt() else Color.WHITE)
                    cornerRadius = 18f * resources.displayMetrics.density
                    if (active) setStroke(2, 0xFF6750A4.toInt())
                }
                setOnClickListener {
                    prefs.edit().putString("keyboard_style", id).apply()
                    render()
                }
            }
            card.addView(TextView(this).apply {
                text = (if (active) "●  " else "○  ") + title
                textSize = 16f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(0xFF201B24.toInt())
            })
            card.addView(TextView(this).apply {
                text = subtitle
                textSize = 13f
                setTextColor(0xFF625D67.toInt())
                setPadding(27, 4, 0, 0)
            })
            root.addView(card, LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = 10
            })
        }

        root.addView(Button(this).apply {
            text = "Открыть эмулятор CMF Watch 3 Pro"
            setOnClickListener {
                startActivity(Intent(this@MainActivity, WatchEmulatorActivity::class.java))
            }
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 18 })

        root.addView(Button(this).apply {
            text = "Включить клавиатуру"
            setOnClickListener { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 12 })
        root.addView(Button(this).apply {
            text = "Выбрать Bulba"
            setOnClickListener {
                val imm = getSystemService(INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
                imm.showInputMethodPicker()
            }
        }, LinearLayout.LayoutParams(-1, -2))
        setContentView(root)
    }
}