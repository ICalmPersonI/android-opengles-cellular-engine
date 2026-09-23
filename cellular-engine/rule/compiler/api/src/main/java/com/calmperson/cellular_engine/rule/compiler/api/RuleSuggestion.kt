package com.calmperson.cellular_engine.rule.compiler.api

sealed interface RuleSuggestion {
    object EnterStructFieldName : RuleSuggestion
    object EnterDefinitionName : RuleSuggestion
    object EnterStateName : RuleSuggestion
    object EnterInteger : RuleSuggestion
    object EnterColor : RuleSuggestion
    class Tokens(val list: List<String>) : RuleSuggestion
}