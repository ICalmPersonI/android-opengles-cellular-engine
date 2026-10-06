package com.calmperson.cellular_engine.rule.compiler.impl.sections.output

import com.calmperson.cellular_engine.rule.compiler.api.RuleDiagnostic
import com.calmperson.cellular_engine.rule.compiler.impl.analyzer.RuleSourceSymbolTable
import com.calmperson.cellular_engine.rule.compiler.impl.sections.expression.ExpressionAnalyzer
import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleDSLParser

class OutputAnalyzer {

    fun validate(
        ctx: RuleDSLParser.OutputSectionContext,
        symbolTable: RuleSourceSymbolTable
    ): List<RuleDiagnostic.Analization> {
        val diagnostics = mutableListOf<RuleDiagnostic.Analization>()
        val expressionAnalyzer = ExpressionAnalyzer(
            symbolTable = symbolTable,
            diagnostics = diagnostics
        )
        validateOutput(ctx.outputBody(), diagnostics, symbolTable, expressionAnalyzer)
        return diagnostics
    }

    private fun validateOutput(
        ctx: RuleDSLParser.OutputBodyContext,
        diagnostics: MutableList<RuleDiagnostic.Analization>,
        symbolTable: RuleSourceSymbolTable,
        expressionAnalyzer: ExpressionAnalyzer
    ) {
        val default = ctx.defaultOutput()
        val cases = ctx.outputCase()
        if (cases == null) {
            val stateName = default.outputState().text
            if (!symbolTable.states.contains(stateName)) {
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

                expressionAnalyzer.analyze(condition)

                if (!symbolTable.states.contains(stateName)) {
                    diagnostics += RuleDiagnostic.UnknownSateError(
                        line = caseId.start.line,
                        column = caseId.start.charPositionInLine,
                        start = caseId.start.startIndex,
                        endExclusive = caseId.start.stopIndex + 1,
                        stateName = stateName
                    )
                }

                val defaultStateName = default.outputState().text
                if (!symbolTable.states.contains(defaultStateName)) {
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