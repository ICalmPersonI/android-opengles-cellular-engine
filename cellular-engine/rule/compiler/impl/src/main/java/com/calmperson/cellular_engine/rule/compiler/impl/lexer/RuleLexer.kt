package com.calmperson.cellular_engine.rule.compiler.impl.lexer

import com.calmperson.cellular_engine.rule.compiler.api.RuleDiagnostic
import com.calmperson.cellular_engine.rule.compiler.impl.AntlrDiagnosticCollector
import com.calmperson.cellular_engine.rule.compiler.impl.parser.RuleDSLLexer
import org.antlr.v4.runtime.CharStream

class RuleLexer(input: CharStream) : RuleDSLLexer(input) {

    private val collector = AntlrDiagnosticCollector()

    val diagnostic: List<RuleDiagnostic>
        get() = collector.errors

    init {
        removeErrorListeners()
        addErrorListener(collector)
    }
}