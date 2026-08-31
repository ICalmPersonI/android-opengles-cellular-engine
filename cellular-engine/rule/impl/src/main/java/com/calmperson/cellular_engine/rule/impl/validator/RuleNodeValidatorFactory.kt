package com.calmperson.cellular_engine.rule.impl.validator

import com.calmperson.cellular_engine.rule.api.RuleNodeValidator
import com.calmperson.rule.expression.api.ExpressionValidator

object RuleNodeValidatorFactory {
    fun create(
        expressionValidator: ExpressionValidator
    ): RuleNodeValidator {
        return RuleNodeValidatorImpl(
            expressionValidator = expressionValidator,
        )
    }
}