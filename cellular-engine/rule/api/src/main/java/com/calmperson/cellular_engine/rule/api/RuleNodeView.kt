package com.calmperson.cellular_engine.rule.api

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
data class RuleNodeView(
    val id: Uuid,
    val version: Int,
    val type: RuleNodeType,
    val op: ActionOp?,
    val expression: String,
    val validation: ValidationResult,
    val left: RuleNodeView? = null,
    val right: RuleNodeView? = null
)