package com.calmperson.cellular_engine.rule.api

import kotlinx.serialization.Serializable

@Serializable
sealed class ValidationResult() {

    @Serializable
    data object Ok : ValidationResult()
    @Serializable
    data class Error(val expectedTypes: List<String>) : ValidationResult()

}