package com.calmperson.rule_builder_fragment.rule_tree_view.tree.parser

import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNode

fun interface RuleTreeNodeFactory {
    fun create(
        level: Int,
        width: Float,
        height: Float,
        backgroundColor: Int,
        onBackgroundColor: Int
    ): RuleTreeNode
}