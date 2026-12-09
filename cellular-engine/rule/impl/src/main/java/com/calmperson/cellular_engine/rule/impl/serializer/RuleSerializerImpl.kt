package com.calmperson.cellular_engine.rule.impl.serializer

import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.RuleFactory
import com.calmperson.cellular_engine.rule.api.serializer.RuleSerializer
import com.calmperson.cellular_engine.rule.compiler.api.RuleCompilationResult
import com.calmperson.cellular_engine.rule.compiler.api.RuleCompiler
import kotlinx.serialization.json.Json
import kotlin.uuid.ExperimentalUuidApi

@OptIn(ExperimentalUuidApi::class)
internal class RuleSerializerImpl(
    private val ruleFactory: RuleFactory,
    private val ruleCompiler: RuleCompiler
) : RuleSerializer {

    override fun serialize(rule: Rule): String {
        val entity = RuleEntity(
            id = rule.id,
            name = rule.name,
            source = rule.source,
            isDeletable = rule.isDeletable,
            timestamp = rule.timestamp
        )
        return Json.encodeToString(entity)
    }

    override fun deserialize(string: String): Rule {
        val entity = Json.decodeFromString<RuleEntity>(string)

        return when (val result = ruleCompiler.compile(entity.source)) {
            is RuleCompilationResult.Failure -> ruleFactory.createDraft(
                id = entity.id,
                name = entity.name,
                source = entity.source,
                isDeletable = entity.isDeletable,
                timestamp = entity.timestamp
            )
            is RuleCompilationResult.Success -> ruleFactory.createCommited(
                id = entity.id,
                name = entity.name,
                source = entity.source,
                isDeletable = entity.isDeletable,
                ruleDefinition = result.definition,
                timestamp = entity.timestamp
            )
        }
    }

}