package com.calmperson.cellular_engine.rule.compiler.impl.sections.color_scheme

import com.calmperson.cellular_engine.rule.compiler.api.RuleDefinition
import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleDSLParser

class ColorSchemeCompiler {

    fun compile(
        ctx: RuleDSLParser.ColorSchemeSectionContext
    ): RuleDefinition.ColorScheme {
        return RuleDefinition.ColorScheme(
            operations = ctx.colorSchemeStatement().map(::compileStatement)
        )
    }

    private fun compileStatement(
        ctx: RuleDSLParser.ColorSchemeStatementContext
    ): RuleDefinition.ColorScheme.ColorOperation {
        val indices = compileIndices(ctx.colorAccess())

        val operation = when {
            ctx.ASSIGN() != null -> {
                RuleDefinition.ColorScheme.ColorOperation.Set(
                    indices = indices,
                    color = parseColor(ctx.colorValue())
                )
            }

            ctx.fillCall() != null -> {
                RuleDefinition.ColorScheme.ColorOperation.Fill(
                    indices = indices,
                    color = parseColor(
                        ctx.fillCall().colorValue()
                    )
                )
            }

            ctx.gradientCall() != null -> {
                val gradient = ctx.gradientCall()

                RuleDefinition.ColorScheme.ColorOperation.Gradient(
                    indices = indices,
                    colors = gradient.colorValue().map(::parseColor)
                )
            }

            ctx.randomColorsCall() != null -> {
                val random = ctx.randomColorsCall()
                RuleDefinition.ColorScheme.ColorOperation.Random(
                    indices = indices,
                    seed = random.integer().text.toInt()
                )
            }

            else -> throw IllegalStateException("Unknown color scheme operation")
        }

        return operation
    }

    private fun compileIndices(
        ctx: RuleDSLParser.ColorAccessContext
    ): List<Int> {
        return ctx.index().map {
            it.integer().text.toInt()
        }
    }

    private fun parseColor(
        ctx: RuleDSLParser.ColorValueContext
    ): Int {
        return ctx.COLOR().text.removePrefix("#").toUInt(16).toInt()
    }

}