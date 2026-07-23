package com.calmperson.cellular_engine.rule.api

interface RuleSerializer {
    fun serialize(rule: Rule): String
    fun deserialize(string: String): Rule
}