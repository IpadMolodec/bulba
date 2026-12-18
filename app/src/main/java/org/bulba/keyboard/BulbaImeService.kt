package org.bulba.keyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.widget.Button
import android.widget.LinearLayout

class BulbaImeService : InputMethodService() {
    private var russian = false
    private var shifted = false

    private data class Palette(
        val background: Int, val key: Int, val special: Int,
        val text: Int, val radius: Float, val gap: Int
    )

    private fun palette(): Palette = when (getSharedPreferences("bulba", MODE_PRIVATE)
        .getString("keyboard_style", "md3")) {
        "nothing" -> Palette(0xFF101010.toInt(), 0xFF242424.toInt(), 0xFFE53935.toInt(), Color.WHITE, 5f, 2)
        "android12" -> Palette(0xFFDCE6F7.toInt(), 0xFFF8F9FF.toInt(), 0xFFC3D5F5.toInt(), 0xFF18243A.toInt(), 18f, 3)
        else -> Palette(0xFFE7E0EC.toInt(), 0xFFFFF7FF.toInt(), 0xFFD0BCFF.toInt(), 0xFF1D192B.toInt(), 18f, 3)
    }

    override fun onCreateInputView(): View = buildKeyboard()

    private fun buildKeyboard(): View {
        val p = palette()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(5, 8, 5, 8)
            setBackgroundColor(p.background)
        }
        val rows = if (russian) listOf(
            listOf("й","ц","у","к","е","н","г","ш","щ","з","х"),
            listOf("ф","ы","в","а","п","р","о","л","д","ж","э"),
            listOf("⇧","я","ч","с","м","и","т","ь","б","ю","⌫"),
            listOf("?123","🌐",",","space",".","↵")
        ) else listOf(
            listOf("q","w","e","r","t","y","u","i","o","p"),
            listOf("a","s","d","f","g","h","j","k","l"),
            listOf("⇧","z","x","c","v","b","n","m","⌫"),
            listOf("?123","🌐",",","space",".","↵")
        )

        rows.forEachIndexed { index, keys ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            keys.forEach { key ->
                val weight = when (key) {
                    "space" -> 3.8f
                    "?123", "⇧", "⌫", "↵", "🌐" -> 1.35f
                    else -> 1.0f
                }
                val button = Button(this).apply {
                    text = when (key) {
                        "space" -> ""
                        "🌐" -> if (russian) "RU" else "EN"
                        else -> if (key.length == 1 && shifted && key[0].isLetter()) key.uppercase() else key
                    }
                    contentDescription = if (key == "space") "Пробел" else key
                    isAllCaps = false
                    textSize = if (key.length > 2) 12f else 18f
                    typeface = Typeface.DEFAULT
                    setTextColor(p.text)
                    background = rounded(if (key in listOf("⇧", "⌫", "↵", "🌐", "?123")) p.special else p.key, p.radius)
                    setPadding(0, 0, 0, 0)
                    minHeight = 46
                    stateListAnimator = null
                    setOnClickListener { handleKey(key) }
                }
                row.addView(button, LinearLayout.LayoutParams(0, if (index == 3) 50 else 48, weight).apply {
                    setMargins(p.gap, 3, p.gap, 3)
                })
            }
            root.addView(row)
        }
        return root
    }

    private fun rounded(color: Int, radius: Float) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = radius * resources.displayMetrics.density
    }

    private fun handleKey(key: String) {
        val ic: InputConnection = currentInputConnection ?: return
        when (key) {
            "⇧" -> shifted = !shifted
            "⌫" -> ic.deleteSurroundingText(1, 0)
            "↵" -> {
                val action = currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION)
                if (action != null && action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
                    ic.performEditorAction(action)
                } else ic.commitText("\n", 1)
            }
            "space" -> ic.commitText(" ", 1)
            "🌐" -> russian = !russian
            "?123" -> ic.commitText("123", 1)
            "," -> ic.commitText(",", 1)
            "." -> ic.commitText(".", 1)
            else -> {
                ic.commitText(if (shifted) key.uppercase() else key, 1)
                shifted = false
            }
        }
        setInputView(buildKeyboard())
    }
}
