package com.calmperson.renderer.renderer.text

import com.calmperson.renderer.renderer.text.Font16x16.FONT_16x16_HEIGHT
import com.calmperson.renderer.renderer.text.Font16x16.FONT_16x16_ROW_WIDTH
import com.calmperson.renderer.renderer.text.Font16x16.FONT_16x16_WIDTH
import com.calmperson.renderer.renderer.text.Font16x16.FONT_16x16

class TextBuilder {

    private val charBuffer = ByteArray(FONT_16x16_WIDTH * FONT_16x16_HEIGHT)

    fun build(str: CharSequence, buffer: ByteArray, bufferSize: Int) {
        val len = str.length

        var i = 0
        while (i < len) {
            if (str[i] < ' ' || str[i] > '~') {
                i++; continue
            }

            val offset: Int = (str[i] - ' ') * FONT_16x16_ROW_WIDTH

            var charBufferIndex = 0
            var j = FONT_16x16_ROW_WIDTH - 2
            while (j >= 0) {
                val left = FONT_16x16[offset + j]
                val right = FONT_16x16[offset + j + 1]

                var sh = 7
                while (sh >= 0) {
                    charBuffer[charBufferIndex++] = ((left shr sh--) and 1).toByte()
                }
                sh = 7
                while (sh >= 0) {
                    charBuffer[charBufferIndex++] = ((right shr sh--) and 1).toByte()
                }

                j -= 2
            }

            var y = 0
            while (y < FONT_16x16_HEIGHT) {
                val dst = y * bufferSize + i * FONT_16x16_WIDTH
                val src = y * FONT_16x16_WIDTH
                System.arraycopy(charBuffer, src, buffer, dst, FONT_16x16_WIDTH)
                y++
            }

            i++
        }
    }
}