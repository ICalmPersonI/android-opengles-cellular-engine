package com.calmperson.rule_builder_fragment.rule_tree_view.tree.parser

import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNode

fun interface RuleTreeNodeFactory {
    fun create(width: Float, height: Float, level: Float): RuleTreeNode
}