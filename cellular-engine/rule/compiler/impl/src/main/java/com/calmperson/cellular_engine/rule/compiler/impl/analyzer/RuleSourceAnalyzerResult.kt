package com.calmperson.cellular_engine.rule.compiler.impl.analyzer

class RuleSourceAnalyzerResult(
    val initialState: AnalyzationResult,
    val struct: AnalyzationResult,
    val definitions: AnalyzationResult,
    val states: AnalyzationResult,
    val output: AnalyzationResult,
    val colorScheme: AnalyzationResult,
    val symbolTable: RuleSourceSymbolTable
)