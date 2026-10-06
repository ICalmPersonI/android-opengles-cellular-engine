package com.calmperson.cellular_engine.rule.compiler.impl.sections.struct

import com.calmperson.cellular_engine.rule.compiler.api.RuleDefinition
import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleDSLParser

internal class StructCompiler {

    fun compile(ctx: RuleDSLParser.StructSectionContext): RuleDefinition.Struct {
        var offset = 0
        return RuleDefinition.Struct(
            fields = ctx.structField().map { field ->
                val name = field.bindingStructFieldName().text
                val bits = field.integer().text.toInt()

                RuleDefinition.Struct.Field(
                    name = name,
                    bits = bits,
                    offset = offset,
                    mask = ((1 shl bits) - 1)
                ).also {
                    offset += bits
                }
            }
        )
    }

}