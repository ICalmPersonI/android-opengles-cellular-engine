package com.calmperson.cellular_engine.rule.compiler.impl.analyzer

import com.calmperson.cellular_engine.rule.compiler.api.RuleDiagnostic

sealed interface AnalyzationResult {
    class Diagnostic(val diagnostic: List<RuleDiagnostic.Analization>) : AnalyzationResult
    class Exception(val exception: kotlin.Exception) : AnalyzationResult
}