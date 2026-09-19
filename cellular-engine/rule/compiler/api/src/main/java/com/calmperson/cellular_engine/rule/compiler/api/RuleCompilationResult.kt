package com.calmperson.cellular_engine.rule.compiler.api

sealed interface RuleCompilationResult {

    val tokens: List<RuleToken>
    val source: String

    data class Success(
        override val tokens: List<RuleToken>,
        override val source: String,
        val definition: RuleDefinition
    ) : RuleCompilationResult

    data class Failure(
        override val tokens: List<RuleToken>,
        override val source: String,
        val diagnostic: List<RuleDiagnostic>
    ) : RuleCompilationResult
}