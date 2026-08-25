package com.calmperson.cellular_engine.rule.api

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

interface Rule {
    @OptIn(ExperimentalUuidApi::class)
    val id: Uuid
    val name: String
    val isValid: Boolean
    val nodeCount: Int
    val constants: Map<String, UByte>
    val view: RuleNodeView?
    val fragmentShader: String

    fun copy(name: String?): Rule
}