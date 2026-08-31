package com.calmperson.cellular_engine.rule.api.serializer

import com.calmperson.cellular_engine.rule.api.Rule

interface RuleSerializer {
    fun serialize(rule: Rule): String
    fun deserialize(string: String): Rule
}