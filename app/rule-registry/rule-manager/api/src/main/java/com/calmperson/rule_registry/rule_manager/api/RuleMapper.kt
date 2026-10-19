package com.calmperson.rule_registry.rule_manager.api

import com.calmperson.cellular_engine.rule.api.Rule

interface RuleMapper {
    fun toEntity(rule: Rule): RuleEntity
    fun toRule(entity: RuleEntity): Rule
}