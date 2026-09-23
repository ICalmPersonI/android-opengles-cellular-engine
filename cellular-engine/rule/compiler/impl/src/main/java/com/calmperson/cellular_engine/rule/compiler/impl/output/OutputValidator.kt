package com.calmperson.cellular_engine.rule.compiler.impl.output

import com.calmperson.cellular_engine.rule.compiler.api.RuleDiagnostic
import com.calmperson.cellular_engine.rule.compiler.impl.ValidationContext
import com.calmperson.cellular_engine.rule.compiler.impl.expression.ExpressionValidator
import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleDSLParser

class OutputValidator(
    private val context: ValidationContext,
    private val expressionValidator: ExpressionValidator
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
        val default = ctx.defaultOutput()
        val cases = ctx.outputCase()
        if (cases == null) {
            val stateName = default.outputState().text
            if (!context.states.contains(stateName)) {
                diagnostics += RuleDiagnostic.UnknownSateError(
                    line = default.start.line,
                    column = default.start.charPositionInLine,
                    start = default.start.startIndex,
                    endExclusive = default.start.stopIndex + 1,
                    stateName = stateName
                )
            }
        } else {
            cases.map { caseCtx ->
                val caseId = caseCtx.outputState()
                val condition = caseCtx.expr()
                val stateName = caseId.text
                diagnostics += expressionValidator.validate(condition)
                if (!context.states.contains(stateName)) {
                    diagnostics += RuleDiagnostic.UnknownSateError(
                        line = caseId.start.line,
                        column = caseId.start.charPositionInLine,
                        start = caseId.start.startIndex,
                        endExclusive = caseId.start.stopIndex + 1,
                        stateName = stateName
                    )
                }

                val defaultStateName = default.outputState().text
                if (!context.states.contains(defaultStateName)) {
                    diagnostics += RuleDiagnostic.UnknownSateError(
                        line = default.start.line,
                        column = default.start.charPositionInLine,
                        start = default.start.startIndex,
                        endExclusive = default.start.stopIndex + 1,
                        stateName = defaultStateName
                    )
                }

            }

        }
    }

}