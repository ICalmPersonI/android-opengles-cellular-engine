package com.calmperson.cellular_engine.rule.impl.color_scheme

import com.calmperson.api.gl.color.Color.Companion.argb8888ToColor
import com.calmperson.cellular_engine.rule.api.color_scheme.ColorScheme
import com.calmperson.cellular_engine.rule.api.color_scheme.ColorSchemeFactory
import com.calmperson.cellular_engine.rule.compiler.api.RuleDefinition

object ColorSchemeFactoryImpl : ColorSchemeFactory {

    override fun of(
        struct: RuleDefinition.Struct,
        definition: RuleDefinition.ColorScheme
    ): ColorScheme {
        val scheme = ColorSchemeImpl(struct)
        definition.operations.forEach { op -> scheme.applyOp(op) }
        return scheme
    }

    private fun ColorSchemeImpl.applyOp(op: RuleDefinition.ColorScheme.ColorOperation) = when (op) {
        is RuleDefinition.ColorScheme.ColorOperation.Fill -> {
            if (op.indices.isEmpty()) {
                fill(argb8888ToColor(op.color.toInt()))
            } else {
                slice(*op.indices.toIntArray()).fill(argb8888ToColor(op.color.toInt()))
            }
        }

        is RuleDefinition.ColorScheme.ColorOperation.Gradient -> {
            if (op.indices.isEmpty()) {
                gradient(
                    colors = op.colors.map(UInt::toInt).map(::argb8888ToColor).toTypedArray()
                )
            } else {
                slice(*op.indices.toIntArray()).gradient(
                    colors = op.colors.map(UInt::toInt).map(::argb8888ToColor).toTypedArray()
                )
            }
        }

        is RuleDefinition.ColorScheme.ColorOperation.Set -> {
            set(*op.indices.toIntArray(), value = argb8888ToColor(op.color.toInt()))
        }

        is RuleDefinition.ColorScheme.ColorOperation.Random -> {
            if (op.indices.isEmpty()) {
                randomColors(op.seed)
            } else {
                slice(*op.indices.toIntArray()).randomColors(op.seed)
            }
        }
    }

}