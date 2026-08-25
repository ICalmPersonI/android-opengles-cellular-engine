package com.calmperson.cellular_engine.rule.impl.serializer

import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.RuleSerializer
import com.calmperson.cellular_engine.rule.impl.RuleImpl
import kotlinx.serialization.json.Json
import kotlin.uuid.ExperimentalUuidApi

@OptIn(ExperimentalUuidApi::class)
class RuleSerializerImpl : RuleSerializer {

    override fun serialize(rule: Rule): String {
        if (rule !is RuleImpl) throw IllegalStateException()
        val entity = RuleEntity(
            id = rule.id,
            name = rule.name,
            tree = rule.tree,
            constants = rule.constants
        )
        return Json.encodeToString(entity)
    }

    override fun deserialize(string: String): Rule {
        val entity = Json.decodeFromString<RuleEntity>(string)
        return RuleImpl(
            id = entity.id,
            name = entity.name,
            tree = entity.tree,
            constants = entity.constants
        )
    }

}