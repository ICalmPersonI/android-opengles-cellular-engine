package com.calmperson.cellular_engine.rule.compiler.impl.states

import com.calmperson.cellular_engine.rule.compiler.api.RuleDiagnostic
import com.calmperson.cellular_engine.rule.compiler.impl.ForbiddenDictionary.GLSL_KEYWORDS
import com.calmperson.cellular_engine.rule.compiler.impl.ForbiddenDictionary.GLSL_RESERVED_KEYWORDS
import com.calmperson.cellular_engine.rule.compiler.impl.ForbiddenDictionary.GLSL_PREFIX
import com.calmperson.cellular_engine.rule.compiler.impl.ForbiddenDictionary.GLSL_SUFFIX
import com.calmperson.cellular_engine.rule.compiler.impl.ValidationContext
import com.calmperson.cellular_engine.rule.compiler.impl.expression.ExpressionValidator
import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleDSLParser

class StatesValidator(
    private val context: ValidationContext,
    private val expressionValidator: ExpressionValidator
) {

    private val diagnostics = mutableListOf<RuleDiagnostic.Validation>()

    fun validate(ctx: RuleDSLParser.StatesSectionContext): List<RuleDiagnostic.Validation> {
        diagnostics.clear()
        ctx.stateDefinition().map(::validateState)
        return diagnostics.toList()
    }

    private fun validateState(
        ctx: RuleDSLParser.StateDefinitionContext
    ) {
        val id = ctx.bindingStateName()
        val name = id.text

        if (GLSL_KEYWORDS.contains(name) || GLSL_RESERVED_KEYWORDS.contains(name)) {
            diagnostics += RuleDiagnostic.ForbiddenWordError(
                line = id.start.line,
                column = id.start.charPositionInLine,
                start = id.start.startIndex,
                endExclusive = id.start.stopIndex + 1,
                word = name,
            )
        }

        if (name.startsWith(GLSL_PREFIX) || GLSL_SUFFIX in name) {
            diagnostics += RuleDiagnostic.ForbiddenIdentifierError(
                line = id.start.line,
                column = id.start.charPositionInLine,
                start = id.start.startIndex,
                endExclusive = id.start.stopIndex + 1,
                identifier = name,
            )
        }

        if (context.states.contains(name)) {
            diagnostics += RuleDiagnostic.DuplicateStateError(
                line = id.start.line,
                column = id.start.charPositionInLine,
                start = id.start.startIndex,
                endExclusive = id.start.stopIndex + 1,
                stateName = name
            )
        } else {
            context.states.add(name)
        }

        val fieldsMemory = hashSetOf<String>()
        ctx.stateField().forEach { field -> validateStateField(field, fieldsMemory) }
    }

    private fun validateStateField(
        ctx: RuleDSLParser.StateFieldContext,
        fieldsMemory: HashSet<String>
    ) {
        val id = ctx.stateFieldName()
        val name = id.text
        val body = ctx.stateFieldBody()

        if (!context.structFields.contains(name)) {
            diagnostics += RuleDiagnostic.UnknownStructFieldError(
                line = id.start.line,
                column = id.start.charPositionInLine,
                start = id.start.startIndex,
                endExclusive = id.start.stopIndex + 1,
                fieldName = name
            )
        }

        if (fieldsMemory.contains(name)) {
            diagnostics += RuleDiagnostic.DuplicateStateFieldError(
                line = id.start.line,
                column = id.start.charPositionInLine,
                start = id.start.startIndex,
                endExclusive = id.start.stopIndex + 1,
                fieldName = name
            )
        } else {
            fieldsMemory.add(name)
        }

        if (body.expr() != null) {
            diagnostics += expressionValidator.validate(body.expr())
        } else {
            body.caseClause().map { caseCtx ->
                val condition = caseCtx.expr(0)
                val value = caseCtx.expr(1)

                diagnostics += expressionValidator.validate(condition)
                diagnostics += expressionValidator.validate(value)
            }
            diagnostics += expressionValidator.validate(body.defaultClause().expr())
        }
    }
}