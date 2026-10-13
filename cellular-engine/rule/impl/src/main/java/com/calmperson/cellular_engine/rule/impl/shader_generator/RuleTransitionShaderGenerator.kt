package com.calmperson.cellular_engine.rule.impl.shader_generator

import com.calmperson.cellular_engine.rule.compiler.api.RuleDefinition
import com.calmperson.spatial_grid.api.shader.transition.TransitionShader

interface RuleTransitionShaderGenerator {
    fun generate(ruleDefinition: RuleDefinition): TransitionShader
}