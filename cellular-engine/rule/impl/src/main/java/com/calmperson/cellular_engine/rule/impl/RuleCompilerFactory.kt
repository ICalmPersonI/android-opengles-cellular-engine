package com.calmperson.cellular_engine.rule.impl

import com.calmperson.cellular_engine.rule.api.RuleCompiler
import com.calmperson.cellular_engine.rule.api.RuleNodeValidator
import com.calmperson.cellular_engine.rule.impl.shader.RuleShaderGeneratorImpl
import com.calmperson.rule.expression.api.Int2UintExpressionReplacer

object RuleCompilerFactory {
    fun create(
        ruleNodeValidator: RuleNodeValidator,
        int2UintExpressionReplacer: Int2UintExpressionReplacer,
    ): RuleCompiler {
        return RuleCompilerImpl(
            ruleNodeValidator = ruleNodeValidator,
            shaderGenerator = RuleShaderGeneratorImpl(int2UintExpressionReplacer)
        )
    }
}