package com.calmperson.cellular_engine.rule.compiler.impl.states

import com.calmperson.cellular_engine.rule.compiler.api.RuleDefinition
import com.calmperson.cellular_engine.rule.compiler.impl.expression.ExpressionCompiler
import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleDSLParser

internal class StatesCompiler(
    private val expressionCompiler: ExpressionCompiler
) {

    fun compile(ctx: RuleDSLParser.StatesSectionContext): RuleDefinition.States {
        return RuleDefinition.States(
            states = ctx.statesDefinition().map(::compileState)
        )
    }

    private fun compileState(
        ctx: RuleDSLParser.StatesDefinitionContext
    ): RuleDefinition.States.State {
        return RuleDefinition.States.State(
            name = ctx.identifier().text,
            fields = ctx.statesField().map(::compileStateField)
        )
    }

    private fun compileStateField(
        ctx: RuleDSLParser.StatesFieldContext
    ): RuleDefinition.States.State.Field {
        val name = ctx.identifier().text
        val body = ctx.statesFieldBody()

        val compiledBody =
            if (body.expr() != null) {
                RuleDefinition.States.State.Field.Body.Formula(
                    expression = expressionCompiler.compile(body.expr())
                )
            } else {
                RuleDefinition.States.State.Field.Body.Decision(
                    cases = body.caseClause().map { caseCtx ->
                        RuleDefinition.States.State.Field.Case(
                            condition = expressionCompiler.compile(caseCtx.expr(0)),
                            value = expressionCompiler.compile(caseCtx.expr(1))
                        )
                    },
                    default = expressionCompiler.compile(body.defaultClause().expr())
                )
            }

        return RuleDefinition.States.State.Field(
            name = name,
            body = compiledBody
        )
    }
}