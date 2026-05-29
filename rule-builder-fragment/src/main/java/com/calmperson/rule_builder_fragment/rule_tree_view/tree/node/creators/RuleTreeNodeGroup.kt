package com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.creators

import com.calmperson.rule_builder_fragment.rule_tree_view.tree.RuleTree
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.InstanceId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNode
import kotlin.collections.map

abstract class RuleTreeNodeGroup(
    val members: List<InstanceId>
) {

    abstract fun copy(nodes: Map<InstanceId, RuleTreeNode>): RuleTreeNodeGroup

    fun members(tree: RuleTree): List<RuleTreeNode> = members.map {
        instanceId -> tree.lookup.getValue(instanceId)
    }

}