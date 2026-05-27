package com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.creators

import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.InstanceId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNode

abstract class RuleTreeNodeGroup(
    val members: List<InstanceId>
) {

    abstract fun copy(nodes: Map<InstanceId, RuleTreeNode>): RuleTreeNodeGroup

}