package com.calmperson.cellular_engine.rule.compiler.api

interface RuleTokenSuggester {
    fun suggestTokensAt(source: CharSequence, caretOffset: Int): RuleSuggestion
}