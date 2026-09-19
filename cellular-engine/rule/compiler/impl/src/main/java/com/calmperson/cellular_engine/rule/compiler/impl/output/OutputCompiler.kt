package com.calmperson.cellular_engine.rule.compiler.impl.output

import com.calmperson.cellular_engine.rule.compiler.api.RuleDefinition
import com.calmperson.cellular_engine.rule.compiler.impl.expression.ExpressionCompiler
import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleDSLParser

internal class OutputCompiler(
    private val expressionCompiler: ExpressionCompiler
)  {

    fun compile(ctx: RuleDSLParser.OutputSectionContext): RuleDefinition.Output {
        return RuleDefinition.Output(
            output = compileOutput(ctx.outputBody())
        )
    }

    private fun compileOutput(
        ctx: RuleDSLParser.OutputBodyContext
    ): RuleDefinition.Output.Definition {
        return if (ctx.identifier() != null) {
            RuleDefinition.Output.Definition.Direct(
                state = ctx.identifier().text
            )
        } else {
            RuleDefinition.Output.Definition.Conditional(
                cases = ctx.outputCase().map { caseCtx ->
                    RuleDefinition.Output.Case(
                        condition = expressionCompiler.compile(caseCtx.expr()),
                        state = caseCtx.identifier().text
                    )
                },
                defaultState = ctx.defaultOutput().identifier().text
            )
        }
    }
}