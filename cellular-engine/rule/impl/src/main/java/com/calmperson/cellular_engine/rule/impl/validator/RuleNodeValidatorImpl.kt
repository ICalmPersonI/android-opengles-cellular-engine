package com.calmperson.cellular_engine.rule.impl.validator

import com.calmperson.cellular_engine.rule.api.RuleNodeValidator
import com.calmperson.cellular_engine.rule.api.node.RuleNodeType
import com.calmperson.cellular_engine.rule.api.node.RuleNodeValidationResult
import com.calmperson.rule.expression.api.ExpressionValidator

internal class RuleNodeValidatorImpl(
    private val expressionValidator: ExpressionValidator
) : RuleNodeValidator {

    override fun validateNode(
        thisType: RuleNodeType, parentType: RuleNodeType?,
        expression: String, constants: Set<String>
    ): RuleNodeValidationResult {
        val typeValidation = validateType(thisType, parentType)
        if (typeValidation != RuleNodeValidationResult.Ok) return typeValidation

        val errors = expressionValidator.validate(expression, constants)

        if (errors.isEmpty()) return RuleNodeValidationResult.Ok

        return RuleNodeValidationResult.Invalid.Expression(errors)
    }

    private fun validateType(thisType: RuleNodeType, parentType: RuleNodeType?): RuleNodeValidationResult {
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
                return RuleNodeValidationResult.Ok
            }
        }

        return RuleNodeValidationResult.Invalid.UnexpectedType(expectedTypes.map { it.simpleName!! })
    }
}