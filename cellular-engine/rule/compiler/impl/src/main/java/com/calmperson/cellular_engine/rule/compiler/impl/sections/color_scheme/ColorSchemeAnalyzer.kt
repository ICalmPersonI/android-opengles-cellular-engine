package com.calmperson.cellular_engine.rule.compiler.impl.sections.color_scheme

import com.calmperson.cellular_engine.rule.compiler.api.RuleDiagnostic
import com.calmperson.cellular_engine.rule.compiler.impl.analyzer.RuleSourceSymbolTable
import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleDSLParser

class ColorSchemeAnalyzer {

    fun validate(
        ctx: RuleDSLParser.ColorSchemeSectionContext,
        symbolTable: RuleSourceSymbolTable
    ): List<RuleDiagnostic.Analization> {
        val diagnostics = mutableListOf<RuleDiagnostic.Analization>()

        ctx.colorSchemeStatement().forEach { statement ->
            validateStatement(statement, symbolTable, diagnostics)
        }

        return diagnostics
    }

    private fun validateStatement(
        ctx: RuleDSLParser.ColorSchemeStatementContext,
        symbolTable: RuleSourceSymbolTable,
        diagnostics: MutableList<RuleDiagnostic.Analization>
    ) {
        val indices = ctx.colorAccess().index().map { it.integer().text.toInt() }

        validateIndices(
            ctx = ctx.colorAccess(),
            indices = indices,
            symbolTable = symbolTable,
            diagnostics = diagnostics
        )

        validateOperation(
            ctx = ctx,
            indices = indices,
            symbolTable = symbolTable,
            diagnostics = diagnostics
        )
    }

    private fun validateIndices(
        ctx: RuleDSLParser.ColorAccessContext,
        indices: List<Int>,
        symbolTable: RuleSourceSymbolTable,
        diagnostics: MutableList<RuleDiagnostic.Analization>
    ) {
        if (indices.size > symbolTable.structFields.size) {
            diagnostics += RuleDiagnostic.TooManyColorIndicesError(
                line = ctx.start.line,
                column = ctx.start.charPositionInLine,
                start = ctx.start.startIndex,
                endExclusive = ctx.start.stopIndex + 1,
                count = indices.size,
            )

            return
        }

        indices.forEachIndexed { index, value ->
            val name = symbolTable.structFields.getKey(index)
            val bits = symbolTable.structFields.getElement(index)
            val max = (1 shl bits) - 1

            if (value !in 0..max) {
                val token = ctx.index(index).integer().INT().symbol

                diagnostics += RuleDiagnostic.ColorIndexOutOfRangeError(
                    line = token.line,
                    column = token.charPositionInLine,
                    start = token.startIndex,
                    endExclusive = token.stopIndex + 1,
                    fieldName = name,
                    value = value,
                    max = max,
                )
            }
        }
    }

    private fun validateOperation(
        ctx: RuleDSLParser.ColorSchemeStatementContext,
        indices: List<Int>,
        symbolTable: RuleSourceSymbolTable,
        diagnostics: MutableList<RuleDiagnostic.Analization>
    ) {
        val dimensions = symbolTable.structFields.size
        val depth = indices.size

        if (depth > dimensions) {
            diagnostics += RuleDiagnostic.InvalidColorAccessDepthError(
                line = ctx.start.line,
                column = ctx.start.charPositionInLine,
                start = ctx.start.startIndex,
                endExclusive = ctx.start.stopIndex + 1,
                depth = depth,
            )

            return
        }

        when {
            ctx.ASSIGN() != null -> {
                if (depth != dimensions) {
                    diagnostics += RuleDiagnostic.ColorAssignmentRequiresCellError(
                        line = ctx.start.line,
                        column = ctx.start.charPositionInLine,
                        start = ctx.start.startIndex,
                        endExclusive = ctx.start.stopIndex + 1,
                    )
                }
            }

            ctx.fillCall() != null -> {
                if (depth >= dimensions) {
                    diagnostics += RuleDiagnostic.ColorOperationRequiresSliceError(
                        line = ctx.start.line,
                        column = ctx.start.charPositionInLine,
                        start = ctx.start.startIndex,
                        endExclusive = ctx.start.stopIndex + 1,
                        operation = "fill",
                    )
                }
            }

            ctx.gradientCall() != null -> {
                if (depth >= dimensions) {
                    diagnostics += RuleDiagnostic.ColorOperationRequiresSliceError(
                        line = ctx.start.line,
                        column = ctx.start.charPositionInLine,
                        start = ctx.start.startIndex,
                        endExclusive = ctx.start.stopIndex + 1,
                        operation = "gradient",
                    )
                }
            }

            ctx.randomColorsCall() != null -> {
                if (depth >= dimensions) {
                    diagnostics += RuleDiagnostic.ColorOperationRequiresSliceError(
                        line = ctx.start.line,
                        column = ctx.start.charPositionInLine,
                        start = ctx.start.startIndex,
                        endExclusive = ctx.start.stopIndex + 1,
                        operation = "randomColors",
                    )
                }
            }

        }
    }
}