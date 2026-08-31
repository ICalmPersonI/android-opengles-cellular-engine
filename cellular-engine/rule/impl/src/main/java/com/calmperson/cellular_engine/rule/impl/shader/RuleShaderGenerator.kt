package com.calmperson.cellular_engine.rule.impl.shader

import com.calmperson.cellular_engine.rule.impl.RuleNode

internal interface RuleShaderGenerator {
    fun generate(constants: Map<String, UByte>, tree: RuleNode?): String
}