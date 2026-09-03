package com.calmperson.rule_registry.rule_view_fragment.impl.dialog.rule_node_context

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ReplacementSpan
import android.text.style.StyleSpan
import com.calmperson.resources.R
import com.calmperson.cellular_engine.rule.api.node.validator.expression_error.ArgumentCountMismatchError
import com.calmperson.cellular_engine.rule.api.node.validator.expression_error.CriticalError
import com.calmperson.cellular_engine.rule.api.node.validator.expression_error.ExpressionError
import com.calmperson.cellular_engine.rule.api.node.validator.expression_error.SyntaxError
import com.calmperson.cellular_engine.rule.api.node.validator.expression_error.UnknownConstantError
import com.calmperson.cellular_engine.rule.api.node.validator.expression_error.UnknownFunctionError
import com.calmperson.cellular_engine.rule.api.node.validator.expression_error.ValueOutOfRange

class ExpressionErrorFormatter(private val context: Context) {

    fun format(expression: String, errors: List<ExpressionError>): CharSequence {
        val errorReport = SpannableStringBuilder()
        val size = errors.size
        errors.map { error ->
            val start = error.column

            val end = when (error) {
                is UnknownConstantError -> start + error.constantName.length - 1
                is UnknownFunctionError -> start + error.functionName.length - 1
                else -> start
            }

            formatErrorSpan(expression, start, end, error.toLocalizedString(context))
        }.forEachIndexed { index, formattedSpan ->
            errorReport.append(formattedSpan)
            if (index < size - 1) {
                errorReport.append("\n\n")
            }
        }

        return errorReport
    }

    private fun formatErrorSpan(
        expression: String,
        start: Int,
        end: Int,
        message: String,
    ): SpannableString {
        val result = SpannableString("$expression\n$message")

        val startIndex = start.coerceIn(0, expression.length - 1)
        val endIndex = end.coerceIn(0, expression.length - 1).coerceAtLeast(startIndex)

        val spanEnd = endIndex + 1

        result.setSpan(
            PaddedBackgroundSpan(Color.YELLOW, Color.BLACK, 4f),
            startIndex,
            spanEnd,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        result.setSpan(
            PaddedBackgroundSpan(Color.YELLOW, Color.BLACK, 4f),
            startIndex,
            spanEnd,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        result.setSpan(
            StyleSpan(Typeface.BOLD),
            startIndex,
            spanEnd,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE,
        )

        return result
    }

    private fun ExpressionError.toLocalizedString(context: Context): String {
        return when (this) {
            is SyntaxError -> when (this.errorType) {
                SyntaxError.Type.IncompleteExpression -> context.getString(
                    R.string.expression_error_incomplete_expression, badToken
                )
                SyntaxError.Type.UnexpectedSymbol -> context.getString(
                    R.string.expression_error_unexpected_symbol, badToken
                )
                SyntaxError.Type.UnknownSymbol -> context.getString(
                    R.string.expression_error_unknown_symbol, badToken
                )
            }
            is UnknownFunctionError -> context.getString(
                R.string.expression_error_unknown_function, functionName
            )
            is ArgumentCountMismatchError -> context.getString(
                R.string.expression_error_argument_count, functionName, expectedCount, actualCount
            )
            is UnknownConstantError -> context.getString(
                R.string.expression_error_unknown_constant, constantName
            )
            is ValueOutOfRange -> context.getString(
                R.string.expression_value_out_of_range, value
            )
            is CriticalError -> context.getString(R.string.expression_error_critical)
        }
    }

    private class PaddedBackgroundSpan(
        private val backgroundColor: Int,
        private val textColor: Int,
        private val paddingHorizontal: Float
    ) : ReplacementSpan() {

        private val rect = RectF()

        override fun getSize(
            paint: Paint, text: CharSequence, start: Int, end: Int, fm: Paint.FontMetricsInt?
        ): Int {
            return (paint.measureText(text, start, end) + paddingHorizontal * 2).toInt()
        }

        override fun draw(
            canvas: Canvas, text: CharSequence, start: Int, end: Int,
            x: Float, top: Int, y: Int, bottom: Int, paint: Paint
        ) {
            val width = paint.measureText(text, start, end)
            rect.set(x, top.toFloat(), x + width + paddingHorizontal * 2, bottom.toFloat())

            paint.color = backgroundColor
            canvas.drawRect(rect, paint)

            paint.color = textColor

            canvas.drawText(text, start, end, x + paddingHorizontal, y.toFloat(), paint)
        }
    }
}