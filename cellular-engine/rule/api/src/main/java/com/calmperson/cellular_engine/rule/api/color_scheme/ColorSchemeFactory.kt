package com.calmperson.cellular_engine.rule.api.color_scheme

import com.calmperson.cellular_engine.rule.compiler.api.RuleDefinition


interface ColorSchemeFactory {
    fun of(struct: RuleDefinition.Struct,  definition: RuleDefinition.ColorScheme): ColorScheme
}