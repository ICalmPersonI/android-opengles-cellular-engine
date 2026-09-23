package com.calmperson.cellular_engine.rule.compiler.impl.definitions

import com.calmperson.cellular_engine.rule.compiler.api.RuleDiagnostic
import com.calmperson.cellular_engine.rule.compiler.impl.ForbiddenDictionary.GLSL_KEYWORDS
import com.calmperson.cellular_engine.rule.compiler.impl.ForbiddenDictionary.GLSL_RESERVED_KEYWORDS
import com.calmperson.cellular_engine.rule.compiler.impl.ForbiddenDictionary.GLSL_PREFIX
import com.calmperson.cellular_engine.rule.compiler.impl.ForbiddenDictionary.GLSL_SUFFIX
import com.calmperson.cellular_engine.rule.compiler.impl.ValidationContext
import com.calmperson.cellular_engine.rule.compiler.impl.expression.ExpressionValidator
import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleDSLParser

class DefinitionsValidator(
    private val context: ValidationContext,
    private val expressionValidator: ExpressionValidator
) {

    private val diagnostics = mutableListOf<RuleDiagnostic.Validation>()

    fun validate(ctx: RuleDSLParser.DefinitionsSectionContext): List<RuleDiagnostic.Validation> {
        diagnostics.clear()
        ctx.definition().forEach(::validateDefinition)
        return diagnostics.toList()
    }

    private fun validateDefinition(ctx: RuleDSLParser.DefinitionContext) {
        val id = ctx.bindingDefinitionName()
        val name = id.text
        val body = ctx.definitionBody()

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

        if (context.definitions.containsKey(name)) {
            diagnostics += RuleDiagnostic.DuplicateDefinitionError(
                line = id.start.line,
                column = id.start.charPositionInLine,
                start = id.start.startIndex,
                endExclusive = id.start.stopIndex + 1,
                definitionName = name
            )
        } else {
            val startOffset = id.start.startIndex
            val stopOffset = body.stop?.stopIndex ?: Int.MAX_VALUE
            context.definitions[name] = startOffset..stopOffset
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