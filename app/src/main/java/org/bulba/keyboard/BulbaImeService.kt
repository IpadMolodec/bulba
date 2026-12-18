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

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        shifted = attribute?.let {
            it.inputType and android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES != 0
        } ?: false
    }

    private fun buildKeyboard(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(5, 8, 5, 8)
            setBackgroundColor(Color.rgb(28, 30, 34))
        }

        val rows = if (russian) {
            listOf(
                listOf("й","ц","у","к","е","н","г","ш","щ","з","х"),
                listOf("ф","ы","в","а","п","р","о","л","д","ж","э"),
                listOf("⇧","я","ч","с","м","и","т","ь","б","ю","⌫"),
                listOf("?123","🌐",",","RU/EN"," . ","↵")
            )
        } else {
            listOf(
                listOf("q","w","e","r","t","y","u","i","o","p"),
                listOf("a","s","d","f","g","h","j","k","l"),
                listOf("⇧","z","x","c","v","b","n","m","⌫"),
                listOf("?123","🌐",",","EN/RU"," . ","↵")
            )
        }

        rows.forEachIndexed { index, keys ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            keys.forEach { key ->
                val weight = when (key) {
                    "EN/RU", "RU/EN" -> 2.0f
                    "?123", "⇧", "⌫", "↵", "🌐" -> 1.35f
                    else -> 1.0f
                }
                val button = Button(this).apply {
                    text = if (key.length == 1 && shifted && key[0].isLetter()) key.uppercase() else key
                    isAllCaps = false
                    textSize = if (key.length > 2) 12f else 18f
                    typeface = Typeface.DEFAULT
                    setTextColor(Color.WHITE)
                    background = rounded(if (key in listOf("⇧", "⌫", "↵", "EN/RU", "RU/EN", "🌐", "?123")) 0xFF59616D.toInt() else 0xFF3B414A.toInt())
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
            " " -> ic.commitText(" ", 1)
            "EN/RU", "RU/EN", "🌐" -> russian = !russian
            "?123" -> ic.commitText("123", 1)
            "," -> ic.commitText(",", 1)
            " . " -> ic.commitText(".", 1)
            else -> {
                val output = if (shifted) key.uppercase() else key
                ic.commitText(output, 1)
                shifted = false
            }
        }
        if (key in listOf("⇧", "EN/RU", "RU/EN", "🌐")) setInputView(buildKeyboard())
        else if (key == "⇧") setInputView(buildKeyboard())
    }
}
