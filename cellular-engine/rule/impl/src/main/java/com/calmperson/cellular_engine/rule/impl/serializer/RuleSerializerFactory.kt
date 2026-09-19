package com.calmperson.cellular_engine.rule.impl.serializer

import com.calmperson.cellular_engine.rule.api.RuleFactory
import com.calmperson.cellular_engine.rule.api.serializer.RuleSerializer
import com.calmperson.cellular_engine.rule.compiler.api.RuleCompiler

object RuleSerializerFactory {
    fun create(ruleFactory: RuleFactory, ruleCompiler: RuleCompiler): RuleSerializer {
        return RuleSerializerImpl(ruleFactory, ruleCompiler)
    }
}