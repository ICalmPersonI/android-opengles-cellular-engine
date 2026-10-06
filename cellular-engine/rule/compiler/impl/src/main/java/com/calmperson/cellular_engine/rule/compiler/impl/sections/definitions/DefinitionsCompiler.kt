package com.calmperson.cellular_engine.rule.compiler.impl.sections.definitions

import com.calmperson.cellular_engine.rule.compiler.api.Body
import com.calmperson.cellular_engine.rule.compiler.api.Case
import com.calmperson.cellular_engine.rule.compiler.api.RuleDefinition
import com.calmperson.cellular_engine.rule.compiler.impl.sections.expression.ExpressionCompiler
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
        val name = ctx.bindingDefinitionName().text
        val body = ctx.definitionBody()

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

        return RuleDefinition.Definitions.Definition(
            name = name,
            body = compiledBody
        )
    }
}