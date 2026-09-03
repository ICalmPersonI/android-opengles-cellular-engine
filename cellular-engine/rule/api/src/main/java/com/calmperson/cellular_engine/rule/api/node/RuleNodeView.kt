package com.calmperson.cellular_engine.rule.api.node

import com.calmperson.cellular_engine.rule.api.action_op.ActionOp
import com.calmperson.cellular_engine.rule.api.node.validator.RuleNodeValidationResult
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
data class RuleNodeView(
    val id: Uuid,
    val version: Int,
    val type: RuleNodeType,
    val op: ActionOp?,
    val expression: String,
    val validation: RuleNodeValidationResult,
    val left: RuleNodeView? = null,
    val right: RuleNodeView? = null
)