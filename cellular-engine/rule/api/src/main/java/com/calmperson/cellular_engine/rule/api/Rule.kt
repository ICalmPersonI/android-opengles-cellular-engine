package com.calmperson.cellular_engine.rule.api

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

interface Rule {
    @OptIn(ExperimentalUuidApi::class)
    val id: Uuid
    val name: String
    val isValid: Boolean
    val fragmentShader: String
    val view: RuleNodeView?
    val nodeCount: Int

    fun getNodeType(nodeId: Int): RuleNodeType?
    fun copy(name: String?): Rule
}