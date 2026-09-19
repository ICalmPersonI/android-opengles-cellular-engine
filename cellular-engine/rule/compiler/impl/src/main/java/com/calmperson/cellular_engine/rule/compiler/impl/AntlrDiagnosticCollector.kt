package com.calmperson.cellular_engine.rule.compiler.impl

import com.calmperson.cellular_engine.rule.compiler.api.RuleDiagnostic
import org.antlr.v4.runtime.BaseErrorListener
import org.antlr.v4.runtime.RecognitionException
import org.antlr.v4.runtime.Recognizer
import org.antlr.v4.runtime.Token

class AntlrDiagnosticCollector : BaseErrorListener() {

    private val _errors = mutableListOf<RuleDiagnostic.Syntax>()

    val errors: List<RuleDiagnostic.Syntax>
        get() = _errors

    override fun syntaxError(
        recognizer: Recognizer<*, *>,
        offendingSymbol: Any?,
        line: Int,
        charPositionInLine: Int,
        msg: String,
        e: RecognitionException?,
    ) {
        val token = offendingSymbol as? Token

        _errors += RuleDiagnostic.Syntax(
            line = line,
            column = charPositionInLine,
            message = msg,
            start = token?.startIndex ?: charPositionInLine,
            endExclusive = (token?.stopIndex ?: charPositionInLine) + 1,
            offendingText = when (token) {
                is Token -> offendingSymbol.text
                else -> null
            },
        )
    }
}