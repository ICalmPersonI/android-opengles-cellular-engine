package com.calmperson.cellular_engine.rule.compiler.impl.color_scheme

import com.calmperson.cellular_engine.rule.compiler.api.RuleDiagnostic
import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleDSLParser

class ColorSchemeValidator {

    private val diagnostics = mutableListOf<RuleDiagnostic.Validation>()
    private lateinit var structInfo: StructInfo

    fun validate(
        ctx: RuleDSLParser.ColorSchemeSectionContext,
        structInfo: StructInfo
    ): List<RuleDiagnostic.Validation> {
        diagnostics.clear()
        this.structInfo = structInfo

        ctx.colorSchemeStatement().forEach { statement ->
            validateStatement(statement)
        }

        return diagnostics.toList()
    }

    private fun validateStatement(
        ctx: RuleDSLParser.ColorSchemeStatementContext
    ) {
        val indices = ctx.colorAccess().index().map { it.integer().text.toInt() }

        validateIndices(
            ctx = ctx.colorAccess(),
            indices = indices
        )

        validateOperation(
            ctx = ctx,
            indices = indices
        )
    }

    private fun validateIndices(
        ctx: RuleDSLParser.ColorAccessContext,
        indices: List<Int>
    ) {
        if (indices.size > structInfo.fields.size) {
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
            val field = structInfo.fields[index]
            val max = (1 shl field.bits) - 1

            if (value !in 0..max) {
                val token = ctx.index(index).integer().INT().symbol

                diagnostics += RuleDiagnostic.ColorIndexOutOfRangeError(
                    line = token.line,
                    column = token.charPositionInLine,
                    start = token.startIndex,
                    endExclusive = token.stopIndex + 1,
                    fieldName = field.name,
                    value = value,
                    max = max,
                )
            }
        }
    }

    private fun validateOperation(
        ctx: RuleDSLParser.ColorSchemeStatementContext,
        indices: List<Int>
    ) {
        val dimensions = structInfo.fields.size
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