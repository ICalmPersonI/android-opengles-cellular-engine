package com.calmperson.rule_registry.rule_view.tree.parser

import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType
import java.util.UUID

internal interface ColorProvider {
    fun getBackgroundColor(type: RuleTreeNodeType, uuid: UUID): Int
    fun getOnBackgroundColor(type: RuleTreeNodeType): Int
}