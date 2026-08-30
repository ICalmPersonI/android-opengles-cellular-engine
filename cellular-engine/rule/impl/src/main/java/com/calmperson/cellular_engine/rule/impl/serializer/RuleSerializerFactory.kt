package com.calmperson.cellular_engine.rule.impl.serializer

import com.calmperson.cellular_engine.rule.api.RuleSerializer
import com.calmperson.cellular_engine.rule.impl.RuleCompiler
import com.calmperson.cellular_engine.rule.impl.expression.ExpressionValidatorImpl
import com.calmperson.cellular_engine.rule.impl.expression.Int2UintExpressionReplacerImpl
import com.calmperson.cellular_engine.rule.impl.rule_shader.RuleShaderGenerator
import com.calmperson.cellular_engine.rule.impl.validator.RuleTreeValidator

object RuleSerializerFactory {
    fun create(): RuleSerializer {
        return RuleSerializerImpl(
            ruleCompiler = RuleCompiler(
                treeValidator = RuleTreeValidator(
                    expressionValidator = ExpressionValidatorImpl()
                ),
                shaderGenerator = RuleShaderGenerator(Int2UintExpressionReplacerImpl())
            )
        )
    }
}