package com.calmperson.rule_registry.rule_view.tree.node.group

import com.calmperson.rule_registry.rule_view.tree.RuleTree
import com.calmperson.rule_registry.rule_view.tree.node.InstanceId
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import kotlin.collections.map

internal abstract class RuleTreeNodeGroup(
    val members: List<InstanceId>
) {

    abstract fun copy(): RuleTreeNodeGroup

    fun members(tree: RuleTree): List<RuleTreeNode> = members.map {
        instanceId -> tree.lookup.getValue(instanceId)
    }

}