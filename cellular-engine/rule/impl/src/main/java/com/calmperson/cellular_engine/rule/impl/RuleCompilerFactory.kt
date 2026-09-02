package com.calmperson.cellular_engine.rule.impl

import com.calmperson.cellular_engine.rule.api.RuleCompiler
import com.calmperson.cellular_engine.rule.api.RuleNodeValidator
import com.calmperson.cellular_engine.rule.impl.shader.RuleShaderGeneratorImpl
import com.calmperson.rule.expression.api.ExpressionCompiler

object RuleCompilerFactory {
    fun create(
        ruleNodeValidator: RuleNodeValidator,
        int2UintExpressionReplacer: ExpressionCompiler,
    ): RuleCompiler {
        return RuleCompilerImpl(
            ruleNodeValidator = ruleNodeValidator,
            shaderGenerator = RuleShaderGeneratorImpl(int2UintExpressionReplacer)
        )
    }
}