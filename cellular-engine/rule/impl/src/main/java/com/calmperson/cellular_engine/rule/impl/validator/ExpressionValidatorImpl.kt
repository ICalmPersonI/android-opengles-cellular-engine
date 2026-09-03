package com.calmperson.cellular_engine.rule.impl.validator

import com.calmperson.cellular_engine.rule.api.node.validator.expression_error.ArgumentCountMismatchError
import com.calmperson.cellular_engine.rule.api.node.validator.expression_error.CriticalError
import com.calmperson.cellular_engine.rule.api.node.validator.expression_error.ExpressionError
import com.calmperson.cellular_engine.rule.api.node.validator.expression_error.SyntaxError
import com.calmperson.cellular_engine.rule.api.node.validator.expression_error.UnknownConstantError
import com.calmperson.cellular_engine.rule.api.node.validator.expression_error.UnknownFunctionError
import com.calmperson.cellular_engine.rule.api.node.validator.expression_error.ValueOutOfRange
import com.calmperson.cellular_engine.rule.expression.parser.ExpressionBaseVisitor
import com.calmperson.cellular_engine.rule.expression.parser.ExpressionLexer
import com.calmperson.cellular_engine.rule.expression.parser.ExpressionParser
import org.antlr.v4.runtime.BaseErrorListener
import org.antlr.v4.runtime.CharStreams
import org.antlr.v4.runtime.CommonTokenStream
import org.antlr.v4.runtime.DefaultErrorStrategy
import org.antlr.v4.runtime.InputMismatchException
import org.antlr.v4.runtime.LexerNoViableAltException
import org.antlr.v4.runtime.NoViableAltException
import org.antlr.v4.runtime.Parser
import org.antlr.v4.runtime.RecognitionException
import org.antlr.v4.runtime.Recognizer
import org.antlr.v4.runtime.misc.Interval

class ExpressionValidatorImpl(
    private val baseConstants: Set<String>,
    private val baseFunctions: Map<String, Int>
) : ExpressionValidator {

    private val visitor = Visitor()

    private val errors = mutableListOf<ExpressionError>()
    private val constants = hashSetOf<String>()

    override fun validate(
        expression: String,
        constants: Set<String>,
    ): List<ExpressionError> {
        this.errors.clear()

        this.constants.clear()
        this.constants.addAll(constants)

        try {
            val input = CharStreams.fromString(expression)

            val lexer = ExpressionLexer(input)
            lexer.removeErrorListeners()
            lexer.addErrorListener(LexerErrorListener())

            val tokens = CommonTokenStream(lexer)

            val parser = ExpressionParser(tokens)
            parser.removeErrorListeners()
            parser.errorHandler = ParserErrorStrategy()

            val tree = parser.parse()

            if (errors.isEmpty()) {
                visitor.visit(tree)
            }

        } catch (_: Exception) {
            errors.add(CriticalError)
        }

        return errors.toList()
    }

    private inner class Visitor : ExpressionBaseVisitor<Unit>() {

        override fun visitIntExpr(ctx: ExpressionParser.IntExprContext?): Unit? {
            val int = ctx?.INT()?.toString()?.toInt() ?: return null

            if (int !in 0..UByte.MAX_VALUE.toInt()) {
                errors.add(
                    ValueOutOfRange(
                        line = ctx.start.line,
                        column = ctx.start.charPositionInLine,
                        value = int
                    )
                )
            }

            return null
        }

        override fun visitCallExpr(ctx: ExpressionParser.CallExprContext): Unit? {
            val funcName = ctx.ID()?.text ?: return visitChildren(ctx)

            val expectedArgs = baseFunctions[funcName]
            if (expectedArgs == null) {
                errors.add(
                    UnknownFunctionError(
                        line = ctx.start.line,
                        column = ctx.start.charPositionInLine,
                        functionName = funcName
                    )
                )
            } else {
                val actualArgs = ctx.exprList()?.expr()?.size ?: 0
                if (expectedArgs != -1 && actualArgs != expectedArgs) {
                    errors.add(
                        ArgumentCountMismatchError(
                            line = ctx.start.line,
                            column = ctx.start.charPositionInLine,
                            functionName = funcName,
                            expectedCount = expectedArgs,
                            actualCount = actualArgs
                        )
                    )
                }
            }

            return visitChildren(ctx)
        }

        override fun visitIdExpr(ctx: ExpressionParser.IdExprContext): Unit? {
            val name = ctx.ID()?.text ?: return null

            if (name !in baseConstants && name !in constants) {
                errors.add(
                    UnknownConstantError(
                        line = ctx.start.line,
                        column = ctx.start.charPositionInLine,
                        constantName = name
                    )
                )
            }

            return null
        }
    }

    private inner class ParserErrorStrategy : DefaultErrorStrategy() {

        override fun reportUnwantedToken(recognizer: Parser) {
            val token = recognizer.currentToken
            errors.add(
                SyntaxError(
                    token.line,
                    token.charPositionInLine,
                    SyntaxError.Type.UnexpectedSymbol,
                    token.text
                )
            )
            super.reportUnwantedToken(recognizer)
        }

        override fun reportMissingToken(recognizer: Parser) {
            val token = recognizer.currentToken
            errors.add(
                SyntaxError(
                    token.line,
                    token.charPositionInLine,
                    SyntaxError.Type.IncompleteExpression,
                    token.text
                )
            )
            super.reportMissingToken(recognizer)
        }

        override fun reportInputMismatch(recognizer: Parser, e: InputMismatchException) {
            val token = e.offendingToken
            errors.add(
                SyntaxError(
                    token.line,
                    token.charPositionInLine,
                    SyntaxError.Type.UnexpectedSymbol,
                    token.text
                )
            )
            super.reportInputMismatch(recognizer, e)
        }

        override fun reportNoViableAlternative(recognizer: Parser, e: NoViableAltException) {
            val token = e.offendingToken
            errors.add(
                SyntaxError(
                    token.line,
                    token.charPositionInLine,
                    SyntaxError.Type.UnexpectedSymbol,
                    token.text
                )
            )
            super.reportNoViableAlternative(recognizer, e)
        }
    }

    private inner class LexerErrorListener : BaseErrorListener() {
        override fun syntaxError(
            recognizer: Recognizer<*, *>?,
            offendingSymbol: Any?,
            line: Int,
            charPositionInLine: Int,
            msg: String?,
            e: RecognitionException?
        ) {
            val badChar = if (e is LexerNoViableAltException) {
                e.inputStream.getText(Interval.of(e.startIndex, e.startIndex))
            } else {
                "?"
            }
            errors.add(
                SyntaxError(
                    line,
                    charPositionInLine,
                    SyntaxError.Type.UnknownSymbol,
                    badChar
                )
            )
        }
    }

}