package com.calmperson.cellular_engine.rule.api

import java.util.UUID

interface Rule {
    val id: UUID
    val name: String
    val isValid: Boolean
    val fragmentShader: String
    val view: RuleNodeView?
    val nodeCount: Int

    fun getNodeType(nodeId: Int): RuleNodeType?
    fun copy(name: String?): Rule
}