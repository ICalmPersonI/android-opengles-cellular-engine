package com.calmperson.cellular_engine.rule.impl.shader

import com.calmperson.cellular_engine.rule.compiler.api.RuleDefinition

interface RuleInitialStateShaderGenerator {
    fun generate(
        initialState: RuleDefinition.InitialState,
        struct: RuleDefinition.Struct
    ): String
}