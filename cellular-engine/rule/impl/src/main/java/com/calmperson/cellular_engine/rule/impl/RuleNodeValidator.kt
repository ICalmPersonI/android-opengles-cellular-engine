package com.calmperson.cellular_engine.rule.impl

import com.calmperson.cellular_engine.rule.api.RuleNodeType
import com.calmperson.cellular_engine.rule.api.ValidationResult

internal object RuleNodeValidator {

    fun validateNode(thisType: RuleNodeType, parentType: RuleNodeType?): ValidationResult {
        val expectedTypes = when (parentType) {
            is RuleNodeType.Set -> listOf(
                RuleNodeType.Action::class,
                RuleNodeType.Condition::class
            )

            is RuleNodeType.Action -> listOf(
                RuleNodeType.Action::class,
                RuleNodeType.Condition::class
            )

            is RuleNodeType.Condition -> listOf(
                RuleNodeType.Set::class,
                RuleNodeType.Condition::class,
                RuleNodeType.Action::class
            )

            null -> listOf(
                RuleNodeType.Set::class
            )
        }

        var i = 0
        while (i < expectedTypes.size) {
            val type = expectedTypes[i++]
            if (type.isInstance(thisType)) {
                return ValidationResult.Ok
            }
        }

        return ValidationResult.Error(expectedTypes.map { it.simpleName!! })
    }

    fun isValid(validationResult: ValidationResult): Boolean {
        return validationResult !is ValidationResult.Error
    }

}