package com.calmperson.cellular_engine.rule.api.node

import com.calmperson.rule.expression.api.ExpressionError
import kotlinx.serialization.Serializable

@Serializable
sealed interface RuleNodeValidationResult {
    @Serializable
    data object Ok : RuleNodeValidationResult

    @Serializable
    sealed interface Invalid : RuleNodeValidationResult {
        @Serializable
        data class UnexpectedType(val expectedTypes: List<String>) : Invalid
        @Serializable
        data class Expression(val errors: List<ExpressionError>): Invalid
    }

}