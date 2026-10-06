package com.calmperson.cellular_engine.rule.compiler.impl.analyzer

import com.calmperson.cellular_engine.rule.compiler.api.RuleDiagnostic

class RuleSourceAnalyzerResult(
    val diagnostic: List<RuleDiagnostic.Analization>,
    val symbolTable: RuleSourceSymbolTable
)