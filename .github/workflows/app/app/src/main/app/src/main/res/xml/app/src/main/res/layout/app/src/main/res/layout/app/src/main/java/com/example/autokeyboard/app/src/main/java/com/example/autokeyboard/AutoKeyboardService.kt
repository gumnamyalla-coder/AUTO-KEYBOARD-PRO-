package com.example.autokeyboard

import android.inputmethodservice.InputMethodService
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.ToggleButton

class AutoKeyboardService : InputMethodService() {

    private var mode = "ALPHA"
    private var delayMs = 25L
    private val handler = Handler(Looper.getMainLooper())

    private val numberDropManager = AutoNumberDropManager(
        onCommitNumber = { text -> currentInputConnection?.commitText(text, 1) },
        onTriggerDrop = { triggerSend() }
    )

    override fun onCreateInputView(): View {
        val view = layoutInflater.inflate(R.layout.keyboard_view, null)

        val btnMode = view.findViewById<Button>(R.id.btnMode)
        btnMode.setOnClickListener {
            mode = when (mode) {
                "OFF" -> "ALPHA"
                "ALPHA" -> "WORD"
                else -> "OFF"
            }
            btnMode.text = "Mode: $mode"
        }

        view.findViewById<ToggleButton>(R.id.btnNumDropToggle)?.setOnCheckedChangeListener { _, isChecked ->
            numberDropManager.isEnabled = isChecked
        }
        view.findViewById<Button>(R.id.btnDigits3)?.setOnClickListener { numberDropManager.setDigitLimit(3) }
        view.findViewById<Button>(R.id.btnDigits4)?.setOnClickListener { numberDropManager.setDigitLimit(4) }
        view.findViewById<Button>(R.id.btnDigits6)?.setOnClickListener { numberDropManager.setDigitLimit(6) }
        view.findViewById<Button>(R.id.btnDropNow)?.setOnClickListener { numberDropManager.dropNextAutoNumber() }

        listOf(R.id.keyA, R.id.keyB, R.id.keyC).forEach { id ->
            view.findViewById<Button>(id)?.setOnClickListener { btn ->
                typeText((btn as Button).text.toString())
            }
        }

        view.findViewById<Button>(R.id.keySpace)?.setOnClickListener {
            typeText(" ")
            if (mode == "WORD") triggerSendWithDelay()
        }

        view.findViewById<Button>(R.id.keySend)?.setOnClickListener {
            triggerSend()
        }

        return view
    }

    private fun typeText(text: String) {
        val ic = currentInputConnection ?: return
        ic.commitText(text, 1)
        if (mode == "ALPHA" && text != " ") {
            triggerSendWithDelay()
        }
    }

    private fun triggerSendWithDelay() {
        if (delayMs <= 0L) triggerSend()
        else handler.postDelayed({ triggerSend() }, delayMs)
    }

    private fun triggerSend() {
        val ic = currentInputConnection ?: return
        val editorInfo = currentInputEditorInfo
        val sent = ic.performEditorAction(EditorInfo.IME_ACTION_SEND)
        if (!sent || editorInfo?.imeOptions == EditorInfo.IME_ACTION_NONE) {
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
        }
    }
}
