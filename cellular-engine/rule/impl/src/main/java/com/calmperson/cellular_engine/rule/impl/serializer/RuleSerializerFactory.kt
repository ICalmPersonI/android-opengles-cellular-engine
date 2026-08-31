package com.calmperson.cellular_engine.rule.impl.serializer

import com.calmperson.cellular_engine.rule.api.RuleCompiler
import com.calmperson.cellular_engine.rule.api.serializer.RuleSerializer

object RuleSerializerFactory {
    fun create(
        ruleCompiler: RuleCompiler
    ): RuleSerializer {
        return RuleSerializerImpl(
            ruleCompiler = ruleCompiler
        )
    }
}