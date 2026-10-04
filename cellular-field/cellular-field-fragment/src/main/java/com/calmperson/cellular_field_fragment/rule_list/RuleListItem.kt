package com.calmperson.cellular_field_fragment.rule_list

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
data class RuleListItem(
    val ruleId: Uuid,
    val ruleName: String
)