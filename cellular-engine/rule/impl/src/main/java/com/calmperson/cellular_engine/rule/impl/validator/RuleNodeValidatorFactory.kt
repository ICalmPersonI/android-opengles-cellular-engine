package com.calmperson.cellular_engine.rule.impl.validator

import com.calmperson.cellular_engine.rule.api.RuleNodeValidator

object RuleNodeValidatorFactory {
    fun create(
        expressionValidator: ExpressionValidator
    ): RuleNodeValidator {
        return RuleNodeValidatorImpl(
            expressionValidator = expressionValidator,
        )
    }
}