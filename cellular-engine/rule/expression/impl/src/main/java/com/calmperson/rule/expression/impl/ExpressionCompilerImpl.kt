package com.calmperson.rule.expression.impl

import com.calmperson.cellular_engine.rule.expression.impl.parser.ExpressionBaseVisitor
import com.calmperson.cellular_engine.rule.expression.impl.parser.ExpressionLexer
import com.calmperson.cellular_engine.rule.expression.impl.parser.ExpressionParser
import com.calmperson.rule.expression.api.ExpressionCompiler
import org.antlr.v4.runtime.CharStreams
import org.antlr.v4.runtime.CommonTokenStream
import org.antlr.v4.runtime.ParserRuleContext

class ExpressionCompilerImpl : ExpressionCompiler {

    override fun compile(expression: String): String {
        val lexer = ExpressionLexer(CharStreams.fromString(expression))
        val tokens = CommonTokenStream(lexer)
        val parser = ExpressionParser(tokens)
        val tree = parser.parse()

        if (parser.numberOfSyntaxErrors > 0) {
            throw IllegalStateException("Syntax error: failed to parse expression")
        }

        val visitor = SmartCodeGenVisitor()
        val result = visitor.visit(tree)

        return result?.code ?: throw IllegalStateException()
    }

    enum class ExprType { INT, BOOL }

    data class CodeResult(
        val code: String,
        val type: ExprType
    ) {
        fun asInt(): String = if (type == ExprType.BOOL) "uint($code)" else code

        fun asBool(): String = if (type == ExprType.INT) "($code != 0)" else code
    }

    class SmartCodeGenVisitor : ExpressionBaseVisitor<CodeResult>() {


        // Universal handler for numeric operations (+, -, *, /, %, &, |, ^, <<, >>)
        private fun visitBinaryInt(ctx: ParserRuleContext, leftCtx: ExpressionParser.ExprContext, rightCtx: ExpressionParser.ExprContext): CodeResult {
            val left = visit(leftCtx).asInt()
            val right = visit(rightCtx).asInt()
            val op = ctx.getChild(1).text
            return CodeResult("$left $op $right", ExprType.INT)
        }

        override fun visitParse(ctx: ExpressionParser.ParseContext): CodeResult {
            val result = visit(ctx.expr())
            return CodeResult(result.asInt(), ExprType.INT)
        }

        override fun visitIntExpr(ctx: ExpressionParser.IntExprContext) = CodeResult("${ctx.text}u", ExprType.INT)
        override fun visitIdExpr(ctx: ExpressionParser.IdExprContext) = CodeResult(ctx.text, ExprType.INT)
        override fun visitCallExpr(ctx: ExpressionParser.CallExprContext): CodeResult {
            val funcName = ctx.ID().text

            val args = ctx.exprList()?.expr()?.joinToString(", ") { exprCtx ->
                visit(exprCtx).asInt()
            } ?: ""

            return CodeResult("$funcName($args)", ExprType.INT)
        }

        override fun visitMulDivExpr(ctx: ExpressionParser.MulDivExprContext) = visitBinaryInt(ctx, ctx.expr(0), ctx.expr(1))
        override fun visitAddSubExpr(ctx: ExpressionParser.AddSubExprContext) = visitBinaryInt(ctx, ctx.expr(0), ctx.expr(1))
        override fun visitShiftExpr(ctx: ExpressionParser.ShiftExprContext) = visitBinaryInt(ctx, ctx.expr(0), ctx.expr(1))
        override fun visitBitwiseAndExpr(ctx: ExpressionParser.BitwiseAndExprContext) = visitBinaryInt(ctx, ctx.expr(0), ctx.expr(1))
        override fun visitBitwiseXorExpr(ctx: ExpressionParser.BitwiseXorExprContext) = visitBinaryInt(ctx, ctx.expr(0), ctx.expr(1))
        override fun visitBitwiseOrExpr(ctx: ExpressionParser.BitwiseOrExprContext) = visitBinaryInt(ctx, ctx.expr(0), ctx.expr(1))

        override fun visitRelationalExpr(ctx: ExpressionParser.RelationalExprContext): CodeResult {
            val left = visit(ctx.expr(0)).asInt()
            val right = visit(ctx.expr(1)).asInt()
            val op = ctx.getChild(1).text
            return CodeResult("$left $op $right", ExprType.BOOL)
        }

        override fun visitEqualityExpr(ctx: ExpressionParser.EqualityExprContext): CodeResult {
            val left = visit(ctx.expr(0))
            val right = visit(ctx.expr(1))
            val op = ctx.getChild(1).text

            val leftCode = if (left.type == right.type) left.code else left.asInt()
            val rightCode = if (left.type == right.type) right.code else right.asInt()
            return CodeResult("$leftCode $op $rightCode", ExprType.BOOL)
        }

        override fun visitLogicalAndExpr(ctx: ExpressionParser.LogicalAndExprContext): CodeResult {
            val left = visit(ctx.expr(0)).asBool()
            val right = visit(ctx.expr(1)).asBool()
            return CodeResult("$left && $right", ExprType.BOOL)
        }

        override fun visitLogicalOrExpr(ctx: ExpressionParser.LogicalOrExprContext): CodeResult {
            val left = visit(ctx.expr(0)).asBool()
            val right = visit(ctx.expr(1)).asBool()
            return CodeResult("$left || $right", ExprType.BOOL)
        }

        override fun visitParensExpr(ctx: ExpressionParser.ParensExprContext): CodeResult {
            val inner = visit(ctx.expr())
            return CodeResult("(${inner.code})", inner.type)
        }
    }

}