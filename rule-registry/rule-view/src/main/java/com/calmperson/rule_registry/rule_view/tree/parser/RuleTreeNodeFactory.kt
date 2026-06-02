package com.calmperson.rule_registry.rule_view.tree.parser

import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode

internal fun interface RuleTreeNodeFactory {
    fun create(
        level: Int,
        width: Float,
        height: Float,
        backgroundColor: Int,
        onBackgroundColor: Int
    ): RuleTreeNode
}