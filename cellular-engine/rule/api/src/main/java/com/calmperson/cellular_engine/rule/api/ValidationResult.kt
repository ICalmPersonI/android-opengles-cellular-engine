package com.calmperson.cellular_engine.rule.api

import com.calmperson.cellular_engine.rule.api.validator.ExpressionError
import kotlinx.serialization.Serializable

@Serializable
sealed interface ValidationResult {
    @Serializable
    data object Ok : ValidationResult

    @Serializable
    sealed interface Invalid : ValidationResult {
        @Serializable
        data class UnexpectedType(val expectedTypes: List<String>) : Invalid
        @Serializable
        data class Expression(val errors: List<ExpressionError>): Invalid
    }

}

