package com.example.autokeyboard

import android.os.Handler
import android.os.Looper

class AutoNumberDropManager(
    private val onCommitNumber: (String) -> Unit,
    private val onTriggerDrop: () -> Unit
) {
    private val handler = Handler(Looper.getMainLooper())

    var isEnabled: Boolean = false
    var targetDigits: Int = 4
    var startNumber: Long = 1L
    var autoIncrement: Boolean = false
    var dropDelayMs: Long = 30L

    private val currentBuffer = StringBuilder()

    fun setDigitLimit(digits: Int) {
        targetDigits = digits.coerceIn(1, 18)
    }

    fun onDigitInput(digitChar: Char, directCommit: (String) -> Unit) {
        if (!digitChar.isDigit()) return

        if (!isEnabled) {
            directCommit(digitChar.toString())
            return
        }

        currentBuffer.append(digitChar)
        directCommit(digitChar.toString())

        if (currentBuffer.length >= targetDigits) {
            currentBuffer.clear()
            scheduleDrop()
        }
    }

    fun dropNextAutoNumber() {
        val formatted = startNumber.toString().padStart(targetDigits, '0').takeLast(targetDigits)
        onCommitNumber(formatted)
        if (autoIncrement) startNumber += 1L
        scheduleDrop()
    }

    private fun scheduleDrop() {
        if (dropDelayMs <= 0L) onTriggerDrop()
        else handler.postDelayed({ onTriggerDrop() }, dropDelayMs)
    }
}
