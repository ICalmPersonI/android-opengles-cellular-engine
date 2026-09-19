package com.calmperson.cellular_engine.rule.compiler.impl.definitions

import com.calmperson.cellular_engine.rule.compiler.api.RuleDefinition
import com.calmperson.cellular_engine.rule.compiler.impl.expression.ExpressionCompiler
import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleDSLParser

internal class DefinitionsCompiler(
    private val expressionCompiler: ExpressionCompiler
) {

    fun compile(ctx: RuleDSLParser.DefinitionsSectionContext): RuleDefinition.Definitions {
        return RuleDefinition.Definitions(
            definitions = ctx.definition().map(::compileDefinition)
        )
    }

    private fun compileDefinition(
        ctx: RuleDSLParser.DefinitionContext
    ): RuleDefinition.Definitions.Definition {
        val name = ctx.identifier().text
        val body = ctx.definitionBody()

        val compiledBody =
            if (body.expr() != null) {
                RuleDefinition.Definitions.Definition.Body.Formula(
                    expression = expressionCompiler.compile(body.expr())
                )
            } else {
                RuleDefinition.Definitions.Definition.Body.Decision(
                    cases = body.caseClause().map { caseCtx ->
                        RuleDefinition.Definitions.Definition.Case(
                            condition = expressionCompiler.compile(caseCtx.expr(0)),
                            value = expressionCompiler.compile(caseCtx.expr(1))
                        )
                    },
                    default = expressionCompiler.compile(body.defaultClause().expr())
                )
            }

        return RuleDefinition.Definitions.Definition(
            name = name,
            body = compiledBody
        )
    }
}