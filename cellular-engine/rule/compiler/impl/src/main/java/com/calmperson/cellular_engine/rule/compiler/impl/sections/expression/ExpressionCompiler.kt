package com.calmperson.cellular_engine.rule.compiler.impl.sections.expression

import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleDSLBaseVisitor
import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleDSLParser
import org.antlr.v4.runtime.ParserRuleContext

internal class ExpressionCompiler : RuleDSLBaseVisitor<ExpressionCompiler.CodeResult>() {

    internal enum class ExprType { INT, BOOL }

    internal data class CodeResult(
        val code: String,
        val type: ExprType
    ) {
        fun asInt(): String = if (type == ExprType.BOOL) "uint($code)" else code
        fun asTrue(): String = if (type == ExprType.INT) "($code != 0u)" else code
        fun asFalse(): String = if (type == ExprType.INT) "($code == 0u)" else "!$code"
    }

    fun compile(ctx: RuleDSLParser.ExprContext): String {
        val result = visit(ctx).asInt()
        return CodeResult(result, ExprType.INT).code
    }

    // Universal handler for numeric operations (+, -, *, /, %, &, |, ^, <<, >>)
    private fun visitBinaryInt(ctx: ParserRuleContext, leftCtx: RuleDSLParser.ExprContext, rightCtx: RuleDSLParser.ExprContext): CodeResult {
        val left = visit(leftCtx).asInt()
        val right = visit(rightCtx).asInt()
        val op = ctx.getChild(1).text
        return CodeResult("$left $op $right", ExprType.INT)
    }

    override fun visitMemberAccessExpr(ctx: RuleDSLParser.MemberAccessExprContext): CodeResult {
        val targetObj = visit(ctx.expr())
        val memberName = ctx.memberName().text
        return CodeResult("${targetObj.code}.$memberName", ExprType.INT)
    }

    override fun visitIntExpr(ctx: RuleDSLParser.IntExprContext) = CodeResult("${ctx.text}u", ExprType.INT)
    override fun visitIdExpr(ctx: RuleDSLParser.IdExprContext) = CodeResult(ctx.text, ExprType.INT)
    override fun visitCallExpr(ctx: RuleDSLParser.CallExprContext): CodeResult {
        val funcName = ctx.identifier().text

        val args = ctx.exprList()?.expr()?.joinToString(", ") { exprCtx ->
            visit(exprCtx).asInt()
        } ?: ""

        return CodeResult("$funcName($args)", ExprType.INT)
    }

    override fun visitMulDivExpr(ctx: RuleDSLParser.MulDivExprContext) = visitBinaryInt(ctx, ctx.expr(0), ctx.expr(1))
    override fun visitAddSubExpr(ctx: RuleDSLParser.AddSubExprContext) = visitBinaryInt(ctx, ctx.expr(0), ctx.expr(1))
    override fun visitShiftExpr(ctx: RuleDSLParser.ShiftExprContext) = visitBinaryInt(ctx, ctx.expr(0), ctx.expr(1))
    override fun visitBitwiseAndExpr(ctx: RuleDSLParser.BitwiseAndExprContext) = visitBinaryInt(ctx, ctx.expr(0), ctx.expr(1))
    override fun visitBitwiseXorExpr(ctx: RuleDSLParser.BitwiseXorExprContext) = visitBinaryInt(ctx, ctx.expr(0), ctx.expr(1))
    override fun visitBitwiseOrExpr(ctx: RuleDSLParser.BitwiseOrExprContext) = visitBinaryInt(ctx, ctx.expr(0), ctx.expr(1))

    override fun visitRelationalExpr(ctx: RuleDSLParser.RelationalExprContext): CodeResult {
        val left = visit(ctx.expr(0)).asInt()
        val right = visit(ctx.expr(1)).asInt()
        val op = ctx.getChild(1).text
        return CodeResult("$left $op $right", ExprType.BOOL)
    }

    override fun visitEqualityExpr(ctx: RuleDSLParser.EqualityExprContext): CodeResult {
        val left = visit(ctx.expr(0))
        val right = visit(ctx.expr(1))
        val op = ctx.getChild(1).text

        val leftCode = if (left.type == right.type) left.code else left.asInt()
        val rightCode = if (left.type == right.type) right.code else right.asInt()
        return CodeResult("$leftCode $op $rightCode", ExprType.BOOL)
    }

    override fun visitLogicalAndExpr(ctx: RuleDSLParser.LogicalAndExprContext): CodeResult {
        val left = visit(ctx.expr(0)).asTrue()
        val right = visit(ctx.expr(1)).asTrue()
        return CodeResult("$left && $right", ExprType.BOOL)
    }

    override fun visitLogicalOrExpr(ctx: RuleDSLParser.LogicalOrExprContext): CodeResult {
        val left = visit(ctx.expr(0)).asTrue()
        val right = visit(ctx.expr(1)).asTrue()
        return CodeResult("$left || $right", ExprType.BOOL)
    }

    override fun visitLogicalNotExpr(ctx: RuleDSLParser.LogicalNotExprContext): CodeResult {
        val innerResult = visit(ctx.expr()).asFalse()
        return CodeResult(innerResult, ExprType.BOOL)
    }

    override fun visitParensExpr(ctx: RuleDSLParser.ParensExprContext): CodeResult {
        val inner = visit(ctx.expr())
        return CodeResult("(${inner.code})", inner.type)
    }

}