package com.calmperson.rule_builder_fragment.rule_tree_view.tree.parser

import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNodeType
import java.util.UUID

interface ColorProvider {
    fun getBackgroundColor(type: RuleTreeNodeType, uuid: UUID): Int
    fun getOnBackgroundColor(type: RuleTreeNodeType): Int
}