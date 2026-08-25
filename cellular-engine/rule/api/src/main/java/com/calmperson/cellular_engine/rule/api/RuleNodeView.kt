package com.calmperson.cellular_engine.rule.api

data class RuleNodeView(
    val id: Int,
    val version: Int,
    val type: RuleNodeType,
    val op: ActionOp?,
    val expression: String,
    val validation: ValidationResult,
    val left: RuleNodeView? = null,
    val right: RuleNodeView? = null
)