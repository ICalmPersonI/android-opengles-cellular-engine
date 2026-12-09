package com.calmperson.cellular_engine.rule.impl.serializer

import kotlinx.serialization.Serializable
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@Serializable
@OptIn(ExperimentalUuidApi::class)
internal data class RuleEntity(
    val id: Uuid,
    val name: String,
    val source: String,
    val isDeletable: Boolean,
    val timestamp: Long
)