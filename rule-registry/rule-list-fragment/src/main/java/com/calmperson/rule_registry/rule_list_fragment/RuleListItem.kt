package com.calmperson.rule_registry.rule_list_fragment

import java.util.UUID


data class RuleListItem(
    val id: UUID,
    val name: String,
    val isValid: Boolean
) {
    override fun toString(): String = name
}