package com.calmperson.cellular_engine.rule.impl

import java.util.concurrent.atomic.AtomicInteger

internal object RuleNodeIdGenerator {
    private val counter = AtomicInteger(1)

    fun nextId(): Int = counter.getAndIncrement()
}