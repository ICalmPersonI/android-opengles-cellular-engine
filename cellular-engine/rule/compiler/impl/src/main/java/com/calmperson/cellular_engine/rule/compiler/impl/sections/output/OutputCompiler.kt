package com.calmperson.cellular_engine.rule.compiler.impl.sections.output

import com.calmperson.cellular_engine.rule.compiler.api.RuleDefinition
import com.calmperson.cellular_engine.rule.compiler.impl.sections.expression.ExpressionCompiler
import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleDSLParser

internal class OutputCompiler(
    private val expressionCompiler: ExpressionCompiler,
)  {

    fun compile(ctx: RuleDSLParser.OutputSectionContext): RuleDefinition.Output {
        return RuleDefinition.Output(
            output = compileOutput(ctx.outputBody())
        )
    }

    private fun compileOutput(
        ctx: RuleDSLParser.OutputBodyContext
    ): RuleDefinition.Output.Definition {
        return if (ctx.outputCase() == null) {
            RuleDefinition.Output.Definition.Direct(
                state = ctx.defaultOutput().outputState().text
            )
        } else {
            RuleDefinition.Output.Definition.Conditional(
                cases = ctx.outputCase().map { caseCtx ->
                    RuleDefinition.Output.Case(
                        condition = expressionCompiler.compile(caseCtx.expr()),
                        state = caseCtx.outputState().text
                    )
                },
                defaultState = ctx.defaultOutput().outputState().text
            )
        }
    }
}