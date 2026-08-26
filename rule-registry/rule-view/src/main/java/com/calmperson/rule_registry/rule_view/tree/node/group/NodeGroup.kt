package com.calmperson.rule_registry.rule_view.tree.node.group

import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import it.unimi.dsi.fastutil.objects.ObjectList

internal interface NodeGroup {
    val version: Int
    val nodes: ObjectList<RuleTreeNode>
    val body: RuleTreeNode
    val errorMessage: RuleTreeNode?
    val showErrorMessageButton: RuleTreeNode?
    fun expand()
    fun collapse()
    fun showErrorMessage()
    fun hideErrorMessage()
    fun copy(nodes: ObjectList<RuleTreeNode>): NodeGroup
}