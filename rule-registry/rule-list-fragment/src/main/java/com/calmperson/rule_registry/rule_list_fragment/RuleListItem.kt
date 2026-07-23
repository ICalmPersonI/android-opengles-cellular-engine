package com.calmperson.rule_registry.rule_list_fragment

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


data class RuleListItem @OptIn(ExperimentalUuidApi::class) constructor(
    val id: Uuid,
    val name: String,
    val isValid: Boolean
) {
    override fun toString(): String = name
}