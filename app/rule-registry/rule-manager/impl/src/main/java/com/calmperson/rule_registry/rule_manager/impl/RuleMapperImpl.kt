package com.calmperson.rule_registry.rule_manager.impl

import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.serializer.RuleSerializer
import com.calmperson.rule_registry.rule_manager.api.RuleMapper
import com.calmperson.rule_registry.rule_manager.api.RuleEntity
import kotlin.uuid.ExperimentalUuidApi

class RuleMapperImpl(
    private val serializer: RuleSerializer
) : RuleMapper {

    @OptIn(ExperimentalUuidApi::class)
    override fun toEntity(rule: Rule): RuleEntity = RuleEntity(
        uuid = rule.id.toString(),
        rule = serializer.serialize(rule),
        timestamp = rule.timestamp
    )

    override fun toRule(entity: RuleEntity): Rule = serializer.deserialize(entity.rule)

}