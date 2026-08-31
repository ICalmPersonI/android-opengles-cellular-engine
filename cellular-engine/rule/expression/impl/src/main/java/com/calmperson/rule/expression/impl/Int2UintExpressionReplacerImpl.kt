package com.calmperson.rule.expression.impl

import com.calmperson.cellular_engine.rule.expression.impl.parser.ExpressionBaseVisitor
import com.calmperson.cellular_engine.rule.expression.impl.parser.ExpressionLexer
import com.calmperson.cellular_engine.rule.expression.impl.parser.ExpressionParser
import com.calmperson.rule.expression.api.Int2UintExpressionReplacer
import org.antlr.v4.runtime.CharStreams
import org.antlr.v4.runtime.CommonTokenStream
import org.antlr.v4.runtime.TokenStreamRewriter

class Int2UintExpressionReplacerImpl : Int2UintExpressionReplacer {

    override fun replace(expression: String): String {
        val lexer = ExpressionLexer(CharStreams.fromString(expression))
        val tokens = CommonTokenStream(lexer)
        val parser = ExpressionParser(tokens)
        val tree = parser.parse()

        val rewriter = TokenStreamRewriter(tokens)
        val visitor = Visitor(rewriter)
        visitor.visit(tree)

        return rewriter.text
    }

    private class Visitor(
        private val rewriter: TokenStreamRewriter
    ) : ExpressionBaseVisitor<Unit>() {

        override fun visitIntExpr(ctx: ExpressionParser.IntExprContext) {
            val newText = "${ctx.text}u"

            rewriter.replace(ctx.start, ctx.stop, newText)

            super.visitIntExpr(ctx)
        }

    }

}