package com.calmperson.cellular_engine.rule.compiler.impl.output

import com.calmperson.cellular_engine.rule.compiler.api.RuleDiagnostic
import com.calmperson.cellular_engine.rule.compiler.impl.ValidationContext
import com.calmperson.cellular_engine.rule.compiler.impl.expression.ExpressionValidator
import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleDSLParser

class OutputValidator(
    private val context: ValidationContext
) {

    private val diagnostics = mutableListOf<RuleDiagnostic.Validation>()

    fun validate(ctx: RuleDSLParser.OutputSectionContext): List<RuleDiagnostic.Validation> {
        diagnostics.clear()
        validateOutput(ctx.outputBody())
        return diagnostics.toList()
    }

    private fun validateOutput(
        ctx: RuleDSLParser.OutputBodyContext
    ) {
        val id = ctx.identifier()
        if (id != null) {
            val stateName = id.text
            if (!context.states.contains(stateName)) {
                diagnostics += RuleDiagnostic.UnknownSateError(
                    line = id.start.line,
                    column = id.start.charPositionInLine,
                    start = id.start.startIndex,
                    endExclusive = id.start.stopIndex + 1,
                    stateName = stateName
                )
            }
        } else {
            ctx.outputCase().map { caseCtx ->
                val caseId = caseCtx.identifier()
                val condition = caseCtx.expr()
                val stateName = caseId.text
                diagnostics += ExpressionValidator(context).validate(condition)
                if (!context.states.contains(stateName)) {
                    diagnostics += RuleDiagnostic.UnknownSateError(
                        line = caseId.start.line,
                        column = caseId.start.charPositionInLine,
                        start = caseId.start.startIndex,
                        endExclusive = caseId.start.stopIndex + 1,
                        stateName = stateName
                    )
                }

            }

            val defaultId = ctx.defaultOutput().identifier()
            val defaultStateName = defaultId.text
            if (!context.states.contains(defaultStateName)) {
                diagnostics += RuleDiagnostic.UnknownSateError(
                    line = defaultId.start.line,
                    column = defaultId.start.charPositionInLine,
                    start = defaultId.start.startIndex,
                    endExclusive = defaultId.start.stopIndex + 1,
                    stateName = defaultStateName
                )
            }

        }
    }

}