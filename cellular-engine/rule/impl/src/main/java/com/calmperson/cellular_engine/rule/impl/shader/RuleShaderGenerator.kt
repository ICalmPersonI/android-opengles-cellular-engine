package com.calmperson.cellular_engine.rule.impl.shader

import com.calmperson.cellular_engine.rule.compiler.api.RuleDefinition

interface RuleShaderGenerator {
    fun generate(
        ruleDefinition: RuleDefinition
    ): String
}