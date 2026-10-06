package com.calmperson.cellular_engine.rule.compiler.impl.sections.states

import com.calmperson.cellular_engine.rule.compiler.api.Body
import com.calmperson.cellular_engine.rule.compiler.api.Case
import com.calmperson.cellular_engine.rule.compiler.api.RuleDefinition
import com.calmperson.cellular_engine.rule.compiler.impl.sections.expression.ExpressionCompiler
import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleDSLParser

internal class StatesCompiler(
    private val expressionCompiler: ExpressionCompiler
) {

    fun compile(ctx: RuleDSLParser.StatesSectionContext): RuleDefinition.States {
        return RuleDefinition.States(
            states = ctx.stateDefinition().map(::compileState)
        )
    }

    private fun compileState(
        ctx: RuleDSLParser.StateDefinitionContext
    ): RuleDefinition.States.State {
        return RuleDefinition.States.State(
            name = ctx.bindingStateName().text,
            fields = ctx.stateField().map(::compileStateField)
        )
    }

    private fun compileStateField(
        ctx: RuleDSLParser.StateFieldContext
    ): RuleDefinition.States.State.Field {
        val name = ctx.stateFieldName().text
        val body = ctx.stateFieldBody()

        val compiledBody =
            if (body.expr() != null) {
                Body.Formula(expression = expressionCompiler.compile(body.expr()))
            } else {
                Body.Decision(
                    cases = body.caseClause().map { caseCtx ->
                        Case(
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