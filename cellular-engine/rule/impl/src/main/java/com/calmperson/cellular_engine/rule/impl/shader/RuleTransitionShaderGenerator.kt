package com.calmperson.cellular_engine.rule.impl.shader

import com.calmperson.cellular_engine.rule.compiler.api.RuleDefinition

interface RuleTransitionShaderGenerator {
    fun generate(ruleDefinition: RuleDefinition): String
}