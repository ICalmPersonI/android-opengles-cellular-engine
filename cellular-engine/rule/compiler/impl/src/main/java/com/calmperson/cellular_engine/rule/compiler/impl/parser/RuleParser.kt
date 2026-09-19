package com.calmperson.cellular_engine.rule.compiler.impl.parser

import com.calmperson.cellular_engine.rule.compiler.api.RuleDiagnostic
import com.calmperson.cellular_engine.rule.compiler.impl.AntlrDiagnosticCollector
import org.antlr.v4.runtime.TokenStream

class RuleParser(tokens: TokenStream) : RuleDSLParser(tokens) {

    private val collector = AntlrDiagnosticCollector()

    val diagnostic: List<RuleDiagnostic>
        get() = collector.errors

    init {
        removeErrorListeners()
        addErrorListener(collector)
    }

}