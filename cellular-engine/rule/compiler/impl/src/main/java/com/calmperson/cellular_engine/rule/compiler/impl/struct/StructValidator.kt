package com.calmperson.cellular_engine.rule.compiler.impl.struct

import com.calmperson.cellular_engine.rule.compiler.api.RuleDiagnostic
import com.calmperson.cellular_engine.rule.compiler.impl.ForbiddenDictionary.GLSL_KEYWORDS
import com.calmperson.cellular_engine.rule.compiler.impl.ForbiddenDictionary.GLSL_RESERVED_KEYWORDS
import com.calmperson.cellular_engine.rule.compiler.impl.ForbiddenDictionary.GLSL_PREFIX
import com.calmperson.cellular_engine.rule.compiler.impl.ForbiddenDictionary.GLSL_SUFFIX
import com.calmperson.cellular_engine.rule.compiler.impl.ValidationContext
import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleDSLParser

class StructValidator(
    private val context: ValidationContext
) {

    private val diagnostics = mutableListOf<RuleDiagnostic.Validation>()

    fun validate(ctx: RuleDSLParser.StructSectionContext): List<RuleDiagnostic.Validation> {
        diagnostics.clear()
        validateFields(ctx)
        return diagnostics.toList()
    }

    private fun validateFields(
        ctx: RuleDSLParser.StructSectionContext
    ): Unit? {
        val fields = ctx.structField()
        if (fields.isEmpty()) {
            diagnostics += RuleDiagnostic.EmptyStructError(
                line = ctx.start.line,
                column = ctx.start.charPositionInLine,
                start = ctx.start.startIndex,
                endExclusive = ctx.start.stopIndex + 1,
            )
        }

        var bitSum = 0
        fields.map { field ->
            val id = field.bindingStructFieldName()
            val name = id.text
            val bitsToken = field.integer().INT().symbol
            val bits = bitsToken.text.toInt()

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

            if (context.structFields.contains(name)) {
                diagnostics += RuleDiagnostic.DuplicateStructFieldError(
                    line = id.start.line,
                    column = id.start.charPositionInLine,
                    start = id.start.startIndex,
                    endExclusive = id.start.stopIndex + 1,
                    fieldName = name,
                )
            } else {
                context.structFields.add(name)
            }

            if (bits !in 1..8) {
                diagnostics += RuleDiagnostic.InvalidFieldBitSizeError(
                    line = bitsToken.line,
                    column = bitsToken.charPositionInLine,
                    fieldName = name,
                    start = bitsToken.startIndex,
                    endExclusive = bitsToken.stopIndex + 1,
                    bits = bits
                )
            }

            bitSum += bits
        }

        if (bitSum !in 1..8) {
            diagnostics += RuleDiagnostic.InvalidStructBitSizeError(
                line = ctx.start.line,
                column = ctx.start.charPositionInLine,
                totalBits = bitSum,
                start = ctx.start.startIndex,
                endExclusive = ctx.start.stopIndex + 1,
            )
        }

        return null
    }
}