package com.calmperson.cellular_engine.rule.impl.validator

import com.calmperson.cellular_engine.rule.api.RuleNodeType
import com.calmperson.cellular_engine.rule.api.ValidationResult
import com.calmperson.cellular_engine.rule.impl.RuleNode
import com.calmperson.cellular_engine.rule.impl.RuleNode.Companion.type
import com.calmperson.cellular_engine.rule.impl.expression.ExpressionValidator
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

internal class RuleTreeValidator(
    private val expressionValidator: ExpressionValidator
) {

    fun validateNode(
        thisType: RuleNodeType, parentType: RuleNodeType?,
        expression: String, userConstants: Set<String>
    ): ValidationResult {
        val typeValidation = validateType(thisType, parentType)
        if (typeValidation != ValidationResult.Ok) return typeValidation

        val errors = when (thisType) {
            RuleNodeType.Action -> expressionValidator.validate(expression, userConstants)
            RuleNodeType.Condition -> expressionValidator.validate(expression, userConstants)
            RuleNodeType.Set -> expressionValidator.validate(expression, userConstants)
        }

        if (errors.isEmpty()) return ValidationResult.Ok

        return ValidationResult.Invalid.Expression(errors)
    }

    @OptIn(ExperimentalUuidApi::class)
    fun validateTree(tree: RuleNode, userConstants: Set<String>): RuleTreeValidationReport {
        val results = mutableMapOf<Uuid, ValidationResult>()

        fun traverse(node: RuleNode?, parent: RuleNode?) {
            if (node == null) return

            val result = validateNode(node.type(), parent?.type(), node.expression, userConstants)
            results[node.id] = result

            traverse(node.left, node)
            traverse(node.right, node)
        }

        traverse(tree, null)
        return RuleTreeValidationReport(results)
    }

    private fun validateType(thisType: RuleNodeType, parentType: RuleNodeType?): ValidationResult {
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

        return ValidationResult.Invalid.UnexpectedType(expectedTypes.map { it.simpleName!! })
    }
}