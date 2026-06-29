package com.calmperson.cellular_engine.rule.api

interface Rule {
    val id: Long
    val name: String
    val isValid: Boolean
    val fragmentShader: String
    val view: RuleNodeView?
    val nodeCount: Int

    fun getNodeType(nodeId: Long): RuleNodeType?
}