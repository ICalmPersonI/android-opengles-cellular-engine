package com.calmperson.cellular_engine.rule.api

class RuleNode(
    val id: Long,
    val type: RuleNodeType,
    val data: String,
    val left: RuleNode? = null,
    val right: RuleNode? = null
)