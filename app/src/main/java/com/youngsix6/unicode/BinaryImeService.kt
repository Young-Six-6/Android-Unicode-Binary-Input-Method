package com.youngsix6.unicode

import android.inputmethodservice.InputMethodService
import android.view.View
import android.widget.Button
import android.widget.TextView

class BinaryImeService : InputMethodService() {

    private val bits = StringBuilder()
    private var status: TextView? = null

    override fun onCreateInputView(): View {
        val v = layoutInflater.inflate(R.layout.keyboard_binary, null)

        status = v.findViewById(R.id.status)

        v.findViewById<Button>(R.id.btn0).setOnClickListener { onBit('0') }
        v.findViewById<Button>(R.id.btn1).setOnClickListener { onBit('1') }
        v.findViewById<Button>(R.id.btnBackspace).setOnClickListener { onBackspace() }

        refreshComposing()
        return v
    }

    private fun onBit(b: Char) {
        bits.append(b)

        if (bits.length == 21) {
            val ok = commit21(bits.toString())
            bits.setLength(0)

            // 无论成功与否都结束 composing，避免残留
            currentInputConnection?.finishComposingText()

            if (!ok) {
                // 不提交、直接清空即可；你要提示可以在这里做 Toast/震动
            }
            refreshComposing()
        } else {
            refreshComposing()
        }
    }

    private fun onBackspace() {
        val ic = currentInputConnection ?: return

        if (bits.isNotEmpty()) {
            bits.setLength(bits.length - 1)
            refreshComposing()
        } else {
            // 缓冲为空时，删掉应用里的字符
            ic.deleteSurroundingText(1, 0)
        }
    }

    private fun refreshComposing() {
        val ic = currentInputConnection
        val composing = bits.toString()

        status?.text = "${bits.length}/21"

        // 这不是候选，是预编辑（下划线那段），你不要的话可以改成直接不调用它
        if (composing.isEmpty()) {
            ic?.finishComposingText()
        } else {
            ic?.setComposingText(composing, 1)
        }
    }

    /** 返回 true 表示提交成功 */
    private fun commit21(binary21: String): Boolean {
        val ic = currentInputConnection ?: return false

        val cp = binary21.toLong(radix = 2)

        // 校验：Unicode 范围 + 排除 UTF-16 surrogate
        if (cp > 0x10FFFFL) return false
        if (cp in 0xD800L..0xDFFFL) return false

        val s = String(Character.toChars(cp.toInt()))
        ic.commitText(s, 1)
        return true
    }
}
