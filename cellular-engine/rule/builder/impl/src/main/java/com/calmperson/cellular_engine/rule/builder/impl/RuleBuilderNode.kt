package com.calmperson.cellular_engine.rule.builder.impl

import com.calmperson.cellular_engine.rule.api.node.RuleNodeSpec

data class RuleBuilderNode(
    val spec: RuleNodeSpec,
) {
    var left: RuleBuilderNode? = null
    var right: RuleBuilderNode? = null
}