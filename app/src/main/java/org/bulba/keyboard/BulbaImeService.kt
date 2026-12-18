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

    override fun onCreateInputView(): View = buildKeyboard()

    private fun buildKeyboard(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(5, 8, 5, 8)
            setBackgroundColor(Color.rgb(28, 30, 34))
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
                    setTextColor(Color.WHITE)
                    background = rounded(if (key in listOf("⇧", "⌫", "↵", "🌐", "?123")) 0xFF59616D.toInt() else 0xFF3B414A.toInt())
                    setPadding(0, 0, 0, 0)
                    minHeight = 48
                    setOnClickListener { handleKey(key) }
                }
                row.addView(button, LinearLayout.LayoutParams(0, if (index == 3) 52 else 50, weight).apply {
                    setMargins(2, 3, 2, 3)
                })
            }
            root.addView(row)
        }
        return root
    }

    private fun rounded(color: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = 12f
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
