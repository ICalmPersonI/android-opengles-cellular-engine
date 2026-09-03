package com.calmperson.cellular_engine.rule.impl

import com.calmperson.cellular_engine.rule.api.RuleCompiler
import com.calmperson.cellular_engine.rule.api.RuleNodeValidator
import com.calmperson.cellular_engine.rule.impl.shader.ExpressionCompiler
import com.calmperson.cellular_engine.rule.impl.shader.RuleShaderGeneratorImpl

object RuleCompilerFactory {
    fun create(
        ruleNodeValidator: RuleNodeValidator,
        expressionCompiler: ExpressionCompiler,
    ): RuleCompiler {
        return RuleCompilerImpl(
            ruleNodeValidator = ruleNodeValidator,
            shaderGenerator = RuleShaderGeneratorImpl(expressionCompiler)
        )
    }
}