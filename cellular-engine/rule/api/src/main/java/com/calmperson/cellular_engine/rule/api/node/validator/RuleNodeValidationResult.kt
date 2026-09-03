package com.calmperson.cellular_engine.rule.api.node.validator

import com.calmperson.cellular_engine.rule.api.node.validator.expression_error.ExpressionError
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