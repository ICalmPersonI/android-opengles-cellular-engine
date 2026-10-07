package com.calmperson.cellular_engine.rule.compiler.impl.sections.initial_state

import com.calmperson.cellular_engine.rule.compiler.api.RuleDiagnostic
import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleDSLParser

class InitialStateAnalyzer {

    fun analyze(ctx: RuleDSLParser.InitialStateSectionContext): List<RuleDiagnostic.Analization> {
        val diagnostics = mutableListOf<RuleDiagnostic.Analization>()
        return diagnostics
    }
}