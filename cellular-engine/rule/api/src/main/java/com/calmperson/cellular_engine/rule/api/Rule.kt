package com.calmperson.cellular_engine.rule.api

interface Rule {
    val id: Long
    val name: String
    val fragmentShader: String
    val tree: RuleNode?
    val nodeCount: Int

    fun getNodeTypeFor(nodeId: Long): RuleNodeType
}