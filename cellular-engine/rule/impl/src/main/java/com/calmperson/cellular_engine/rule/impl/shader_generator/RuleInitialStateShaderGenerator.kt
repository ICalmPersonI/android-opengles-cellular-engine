package com.calmperson.cellular_engine.rule.impl.shader_generator

import com.calmperson.cellular_engine.rule.compiler.api.RuleDefinition
import com.calmperson.spatial_grid.api.shader.fill.FillShader

interface RuleInitialStateShaderGenerator {
    fun generate(
        initialState: RuleDefinition.InitialState,
        struct: RuleDefinition.Struct
    ): FillShader
}