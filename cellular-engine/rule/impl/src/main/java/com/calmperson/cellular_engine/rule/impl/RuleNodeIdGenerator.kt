package com.calmperson.cellular_engine.rule.impl

import java.util.concurrent.atomic.AtomicLong

internal object RuleNodeIdGenerator {
    private val counter = AtomicLong(1L)

    fun nextId(): Long = counter.getAndIncrement()
}