package com.calmperson.cellular_engine.rule.compiler.impl

import org.antlr.v4.runtime.CharStream
import org.antlr.v4.runtime.IntStream
import org.antlr.v4.runtime.misc.Interval
import kotlin.math.max
import kotlin.math.min


class CharSequenceCharStream(
    private val text: CharSequence
) : CharStream {
    private var index = 0

    override fun consume() {
        if (index < text.length) {
            index++
        }
    }

    override fun LA(i: Int): Int {
        if (i == 0) return 0


        val target = if (i > 0) index + i - 1 else index + i
        if (target < 0 || target >= text.length) {
            return IntStream.EOF
        }

        return text.get(target).code
    }

    override fun mark(): Int {
        return -1
    }

    override fun release(marker: Int) {}

    override fun index(): Int {
        return index
    }

    override fun seek(index: Int) {
        this.index = index
    }

    override fun size(): Int {
        return text.length
    }

    override fun getSourceName(): String {
        return IntStream.UNKNOWN_SOURCE_NAME
    }

    override fun getText(interval: Interval): String {
        val start = max(0, interval.a)
        val stop = min(text.length, interval.b + 1)
        if (start >= stop) return ""

        return text.subSequence(start, stop).toString()
    }
}