package com.calmperson.rule_registry.rule_view.tree.parser

import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode

internal fun interface RuleTreeNodeFactory {
    fun create(level: Int, index: Int): RuleTreeNode
}