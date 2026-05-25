package com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.creators

import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.InstanceId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNode

abstract class RuleTreeNodeGroup(
    val members: List<RuleTreeNode>
) {

    abstract fun copy(newNodes: Map<InstanceId, RuleTreeNode>): RuleTreeNodeGroup

    fun copyState(from: RuleTreeNodeGroup) {
        if (members.size != from.members.size) throw IllegalStateException()

        val size = members.size
        for (i in 0 until size) {
            from.members[i].applyTo(members[i])
        }
    }

}