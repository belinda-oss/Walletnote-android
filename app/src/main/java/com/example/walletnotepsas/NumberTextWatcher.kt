package com.example.walletnotepsas

import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import java.text.NumberFormat
import java.util.Locale

class NumberTextWatcher(private val editText: EditText) : TextWatcher {
    private var isUpdating = false
    private val locale = Locale("id", "ID")
    private val formatter = NumberFormat.getInstance(locale)

    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

    override fun afterTextChanged(s: Editable?) {
        if (isUpdating || s == null) return
        isUpdating = true

        val originalString = s.toString()
        val selectionStart = editText.selectionStart
        
        var dotsBeforeCursor = 0
        for (i in 0 until selectionStart.coerceAtMost(originalString.length)) {
            if (originalString[i] == '.') {
                dotsBeforeCursor++
            }
        }

        val cleanString = originalString.replace(".", "")
        if (cleanString.isNotEmpty()) {
            try {
                val parsed = cleanString.toDouble()
                val formattedString = formatter.format(parsed)
                editText.setText(formattedString)

                val digitsBeforeCursor = selectionStart - dotsBeforeCursor
                var newSelection = 0
                var digitsCount = 0
                for (i in 0 until formattedString.length) {
                    if (formattedString[i] != '.') {
                        digitsCount++
                    }
                    if (digitsCount <= digitsBeforeCursor) {
                        newSelection = i + 1
                    } else {
                        break
                    }
                }
                
                editText.setSelection(newSelection.coerceIn(0, formattedString.length))
            } catch (e: Exception) {
                // Ignore
            }
        } else {
            editText.setText("")
        }

        isUpdating = false
    }
}
