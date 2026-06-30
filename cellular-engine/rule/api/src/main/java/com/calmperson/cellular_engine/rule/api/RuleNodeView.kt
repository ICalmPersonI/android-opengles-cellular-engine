package com.calmperson.cellular_engine.rule.api

class RuleNodeView(
    val id: Int,
    val version: Int,
    val type: RuleNodeType,
    val data: String,
    val validation: ValidationResult,
    val left: RuleNodeView? = null,
    val right: RuleNodeView? = null
)