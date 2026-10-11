package com.calmperson.rule_registry.rule_view_fragment.impl.panel.rule_editor

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.text.InputType
import android.text.Spanned
import android.text.style.CharacterStyle
import android.text.style.ForegroundColorSpan
import android.text.style.UnderlineSpan
import android.util.AttributeSet
import android.view.Gravity
import android.view.inputmethod.EditorInfo
import androidx.appcompat.widget.AppCompatEditText
import com.calmperson.cellular_engine.rule.compiler.api.RuleDiagnostic
import com.calmperson.cellular_engine.rule.compiler.api.RuleToken
import com.calmperson.resources.R

class RuleEditor @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : AppCompatEditText(context, attrs) {

    companion object {
        const val MAX_EMS = 100
        const val MAX_LINES = 500
    }

    private val colorColor = resources.getColor(R.color.syntax_color, context.theme)
    private val commentColor = resources.getColor(R.color.syntax_comment, context.theme)
    private val constantColor = resources.getColor(R.color.syntax_constant, context.theme)
    private val definitionColor = resources.getColor(R.color.syntax_definition, context.theme)
    private val functionColor = resources.getColor(R.color.syntax_function, context.theme)
    private val keywordColor = resources.getColor(R.color.syntax_keyword, context.theme)
    private val numberColor = resources.getColor(R.color.syntax_number, context.theme)
    private val operatorColor = resources.getColor(R.color.syntax_operator, context.theme)
    private val punctuationColor = resources.getColor(R.color.syntax_punctuation, context.theme)
    private val stateColor = resources.getColor(R.color.syntax_state, context.theme)
    private val structFieldColor = resources.getColor(R.color.syntax_struct_field, context.theme)
    private val unknownColor = resources.getColor(R.color.syntax_unknown, context.theme)
    private val syntaxErrorColor = resources.getColor(R.color.syntax_error, context.theme)

    init {
        maxEms = MAX_EMS
        maxLines = MAX_LINES

        setRawInputType(
            InputType.TYPE_CLASS_TEXT or
                    InputType.TYPE_TEXT_FLAG_MULTI_LINE or
                    InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS or
                    InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
        )

        imeOptions = EditorInfo.IME_ACTION_NONE or EditorInfo.IME_FLAG_NO_EXTRACT_UI

        isSingleLine = false
        setHorizontallyScrolling(false)

        gravity = Gravity.TOP or Gravity.START

        importantForAutofill = IMPORTANT_FOR_AUTOFILL_NO

        background = null
    }

    private var onSelectionChangedListener: ((Int, Int) -> Unit)? = null

    override fun onSelectionChanged(selectionStart: Int, selectionEnd: Int) {
        super.onSelectionChanged(selectionStart, selectionEnd)
        onSelectionChangedListener?.invoke(selectionStart, selectionEnd)
    }

    fun setOnSelectionChangedListener(listener: (selectionStart: Int, selectionEnd: Int) -> Unit) {
        onSelectionChangedListener = listener
    }

    fun insertTextAtCursor(text: String) {
        val editable = editableText ?: return

        val start = selectionStart.coerceAtLeast(0)
        val end = selectionEnd.coerceAtLeast(0)

        editable.replace(minOf(start, end), maxOf(start, end), text)
    }

    fun update(
        source: String, selectionStart: Int, selectionEnd: Int,
        tokens: List<RuleToken>, diagnostic: List<RuleDiagnostic>
    ) {
        if (!text.contentEquals(source)) {
            setText(source)
            setSelection(selectionStart, selectionEnd)
        }
        applySpans(tokens, diagnostic)
    }

    private fun applySpans(tokens: List<RuleToken>, diagnostic: List<RuleDiagnostic>) {
        val editable = text ?: return

        beginBatchEdit()
        val spans = editable.getSpans(0, editable.length, CharacterStyle::class.java)
        for (span in spans) {
            editable.removeSpan(span)
        }

        try {
            val oldSpans = editable.getSpans(0, editable.length, ForegroundColorSpan::class.java)
            for (span in oldSpans) {
                editable.removeSpan(span)
            }

            for (token in tokens) {
                if (token.start >= 0 && token.endExclusive <= editable.length) {
                    editable.setSpan(
                        ForegroundColorSpan(token.getColor()),
                        token.start,
                        token.endExclusive,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                    )
                }
            }

            for (token in diagnostic) {
                if (token.start >= 0 && token.endExclusive <= editable.length) {
                    editable.setSpan(
                        UnderlineSpan(),
                        token.start,
                        token.endExclusive,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                    )
                    editable.setSpan(
                        ForegroundColorSpan(syntaxErrorColor),
                        token.start,
                        token.endExclusive,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                    )
                }
            }
        } finally {
            endBatchEdit()
        }
    }

    private fun RuleToken.getColor(): Int = when (this) {
        is RuleToken.Color          -> colorColor
        is RuleToken.Comment        -> commentColor
        is RuleToken.Constant       -> constantColor
        is RuleToken.Definition     -> definitionColor
        is RuleToken.Function       -> functionColor
        is RuleToken.Keyword        -> keywordColor
        is RuleToken.Number         -> numberColor
        is RuleToken.Operator       -> operatorColor
        is RuleToken.Punctuation    -> punctuationColor
        is RuleToken.State          -> stateColor
        is RuleToken.StructField    -> structFieldColor
        is RuleToken.Unknown        -> unknownColor
    }

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.GRAY
    }

    private val numberMargin: Float = 16f
    private var basePaddingLeft: Int = paddingLeft
    private var extraPaddingLeft: Int = 0

    init {
        linePaint.textSize = textSize
        linePaint.typeface = typeface
    }

    override fun setPadding(left: Int, top: Int, right: Int, bottom: Int) {
        basePaddingLeft = left
        super.setPadding(basePaddingLeft + extraPaddingLeft, top, right, bottom)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)

        val neededExtraPadding = calculateLineNumberWidth()

        if (neededExtraPadding != extraPaddingLeft) {
            extraPaddingLeft = neededExtraPadding

            super.setPadding(
                basePaddingLeft + extraPaddingLeft,
                paddingTop,
                paddingRight,
                paddingBottom
            )
            super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        }
    }

    private fun calculateLineNumberWidth(): Int {
        val totalLines = maxOf(1, lineCount)
        val digitsCount = totalLines.toString().length
        return (linePaint.measureText("9".repeat(digitsCount)) + numberMargin).toInt()
    }


    override fun onDraw(canvas: Canvas) {
        val layout = layout ?: return

        val topPadding = extendedPaddingTop

        val firstLine = layout.getLineForVertical(scrollY)
        val lastLine = layout.getLineForVertical(scrollY + height)

        var i = firstLine
        while (i <= lastLine) {
            val lineBaseline = layout.getLineBaseline(i)
            val numberStr = (i + 1).toString()
            val numberWidth = linePaint.measureText(numberStr)

            val x = (basePaddingLeft + extraPaddingLeft - numberMargin) - numberWidth
            val y = (lineBaseline + topPadding).toFloat()

            canvas.drawText(numberStr, x, y, linePaint)
            i++
        }

        super.onDraw(canvas)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        onSelectionChangedListener = null
    }

}