package com.calmperson.cellular_engine.rule.impl.serializer

import com.calmperson.cellular_engine.rule.api.RuleSerializer

object RuleSerializerFactory {
    fun create(): RuleSerializer {
        return RuleSerializerImpl()
    }
}