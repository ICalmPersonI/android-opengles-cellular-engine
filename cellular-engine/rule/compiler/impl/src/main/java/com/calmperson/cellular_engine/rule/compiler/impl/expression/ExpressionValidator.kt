package com.calmperson.cellular_engine.rule.compiler.impl.expression

import com.calmperson.cellular_engine.rule.compiler.api.RuleDiagnostic
import com.calmperson.cellular_engine.rule.compiler.api.RuleSpec
import com.calmperson.cellular_engine.rule.compiler.impl.ValidationContext
import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleDSLBaseVisitor
import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleDSLParser

class ExpressionValidator(
    private val context: ValidationContext
) : RuleDSLBaseVisitor<Unit?>() {

    private val diagnostics = mutableListOf<RuleDiagnostic.Validation>()

    fun validate(ctx: RuleDSLParser.ExprContext): List<RuleDiagnostic.Validation> {
        diagnostics.clear()
        visit(ctx)
        return diagnostics.toList()
    }

    override fun visitMemberAccessExpr(
        ctx: RuleDSLParser.MemberAccessExprContext
    ): Unit? {
        val id = ctx.identifier()
        val name = id?.text ?: return null

        if (name !in context.structFields) {
            diagnostics += RuleDiagnostic.UnknownStructFieldError(
                line = id.start.line,
                column = id.start.charPositionInLine,
                start = id.start.startIndex,
                endExclusive = id.start.stopIndex + 1,
                fieldName = name
            )
        }

        return visitChildren(ctx)
    }

    override fun visitCallExpr(
        ctx: RuleDSLParser.CallExprContext
    ): Unit? {
        val id = ctx.identifier()
        val funcName = id?.text ?: return visitChildren(ctx)

        val expectedArgs = context.functions[funcName]

        if (expectedArgs == null) {
            diagnostics += RuleDiagnostic.UnknownFunctionError(
                line = id.start.line,
                column = id.start.charPositionInLine,
                start = id.start.startIndex,
                endExclusive = id.start.stopIndex + 1,
                functionName = funcName
            )
        } else {
            val actualArgs = ctx.exprList()?.expr()?.size ?: 0

            if (expectedArgs.argumentCount is RuleSpec.FunctionDefinition.ArgumentCount.Exact) {
                val count = (expectedArgs.argumentCount as RuleSpec.FunctionDefinition.ArgumentCount.Exact).count
                if (count != actualArgs) {
                    diagnostics += RuleDiagnostic.ArgumentCountMismatchError(
                        line = id.start.line,
                        column = id.start.charPositionInLine,
                        start = id.start.startIndex,
                        endExclusive = id.start.stopIndex + 1,
                        functionName = funcName,
                        expectedCount = count,
                        actualCount = actualArgs
                    )
                }
            }
        }

        return visitChildren(ctx)
    }

    override fun visitIdExpr(ctx: RuleDSLParser.IdExprContext): Unit? {
        val id = ctx.identifier()
        val name = id?.text ?: return null

        if (name !in context.constants &&
            name !in context.definitions &&
            name !in context.states
        ) {
            diagnostics += RuleDiagnostic.UndefinedIdentifierError(
                line = id.start.line,
                column = id.start.charPositionInLine,
                start = id.start.startIndex,
                endExclusive = id.start.stopIndex + 1,
                name = name
            )
        }

        return null
    }

}