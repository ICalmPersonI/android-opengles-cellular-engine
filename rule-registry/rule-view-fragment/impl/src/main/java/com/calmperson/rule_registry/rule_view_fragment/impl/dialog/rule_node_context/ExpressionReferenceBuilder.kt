package com.calmperson.rule_registry.rule_view_fragment.impl.dialog.rule_node_context

import android.content.Context
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.LeadingMarginSpan
import android.text.style.StyleSpan
import android.graphics.Typeface
import android.text.style.BulletSpan
import android.text.style.TextAppearanceSpan
import com.calmperson.resources.R

class ExpressionReferenceBuilder(private val context: Context) {

    fun buildOperator(
        name: String,
        description: CharSequence
    ): Spannable {
        return SpannableStringBuilder().apply {

            val nameStart = length
            append(name)
            setSpan(
                TextAppearanceSpan(context, R.style.FormulaTextAppearance),
                nameStart,
                length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            setSpan(
                StyleSpan(Typeface.BOLD),
                nameStart,
                length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )

            append(" — ")
            append(description)

            setSpan(
                BulletSpan(16),
                0,
                length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
    }

    fun buildConstant(
        name: String,
        description: CharSequence
    ): Spannable {
        return SpannableStringBuilder().apply {

            val nameStart = length
            append(name)
            setSpan(
                TextAppearanceSpan(context, R.style.FormulaTextAppearance),
                nameStart,
                length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            setSpan(
                StyleSpan(Typeface.BOLD),
                nameStart,
                length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )

            append(" — ")
            append(description)

            setSpan(
                BulletSpan(16),
                0,
                length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
    }

    fun buildFunction(
        name: String,
        description: CharSequence,
        arguments: List<Argument>
    ): Spannable {
        return SpannableStringBuilder().apply {

            // Function signature
            val signatureStart = length

            append(name)
            setSpan(
                TextAppearanceSpan(context, R.style.FormulaTextAppearance),
                signatureStart,
                length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            setSpan(
                StyleSpan(Typeface.BOLD),
                signatureStart,
                length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )

            append("(")

            arguments.forEachIndexed { index, argument ->
                if (index > 0) append(", ")

                val start = length
                append(argument.name)

                setSpan(
                    TextAppearanceSpan(context, R.style.FormulaTextAppearance),
                    start,
                    length,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }

            append(")")

            // Function description
            append("\n")

            val descriptionStart = length
            append(description)

            setSpan(
                LeadingMarginSpan.Standard(24),
                descriptionStart,
                length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )

            // Arguments
            if (arguments.isNotEmpty()) {
                append("\n\n")

                val argumentsStart = length

                arguments.forEachIndexed { index, argument ->
                    if (index > 0) {
                        append("\n")
                    }

                    val argumentStart = length
                    append(argument.name)

                    setSpan(
                        TextAppearanceSpan(
                            context,
                            R.style.FormulaTextAppearance
                        ),
                        argumentStart,
                        length,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                    )
                    setSpan(
                        StyleSpan(Typeface.BOLD),
                        argumentStart,
                        length,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                    )

                    append(" — ")
                    append(argument.description)
                }

                setSpan(
                    LeadingMarginSpan.Standard(24),
                    argumentsStart,
                    length,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }

            append('\n')

            setSpan(
                BulletSpan(16),
                0,
                length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
    }

    data class Argument(
        val name: String,
        val description: CharSequence
    )

}