package com.calmperson.cellular_engine.rule.impl.validator

import com.calmperson.cellular_engine.rule.api.ValidationResult
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
internal class RuleTreeValidationReport(
    val nodeResults: Map<Uuid, ValidationResult>
) {
    val isValid: Boolean = nodeResults.values.all { it is ValidationResult.Ok }

    fun getResult(nodeId: Uuid): ValidationResult = nodeResults[nodeId] ?: ValidationResult.Ok
}