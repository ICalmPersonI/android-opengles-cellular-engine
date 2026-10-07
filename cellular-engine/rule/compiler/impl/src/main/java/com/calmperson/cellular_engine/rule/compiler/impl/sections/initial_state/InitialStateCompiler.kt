package com.calmperson.cellular_engine.rule.compiler.impl.sections.initial_state

import com.calmperson.cellular_engine.rule.compiler.api.RuleDefinition
import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleDSLParser

class InitialStateCompiler {

    fun compile(ctx: RuleDSLParser.InitialStateSectionContext): RuleDefinition.InitialState {
        return when {
            ctx.EMPTY() != null -> RuleDefinition.InitialState.Empty
            ctx.RANDOM() != null -> RuleDefinition.InitialState.Random(ctx.integer().INT().text.toInt())
            ctx.RADIAL_WAVES() != null -> RuleDefinition.InitialState.RadialWaves(ctx.integer().INT().text.toInt())
            ctx.SQUARE() != null -> RuleDefinition.InitialState.Square(ctx.integer().INT().text.toInt())
            else -> throw IllegalStateException()
        }
    }

}