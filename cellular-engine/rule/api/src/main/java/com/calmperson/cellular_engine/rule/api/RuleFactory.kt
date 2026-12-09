package com.calmperson.cellular_engine.rule.api

import com.calmperson.cellular_engine.rule.compiler.api.RuleDefinition
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
interface RuleFactory {

    fun createCommited(
        id: Uuid,
        name: String,
        source: String,
        isDeletable: Boolean,
        timestamp: Long,
        ruleDefinition: RuleDefinition
    ): Rule.Commited

    fun createDraft(
        id: Uuid,
        name: String,
        source: String,
        isDeletable: Boolean,
        timestamp: Long
    ): Rule.Draft

}