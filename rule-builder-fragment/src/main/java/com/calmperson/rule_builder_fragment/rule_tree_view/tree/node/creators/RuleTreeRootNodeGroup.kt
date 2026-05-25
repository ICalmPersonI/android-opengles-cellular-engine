package com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.creators

import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.DomainId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.InstanceId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RootAddRightButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNode
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeTextNode
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.Space
import java.util.UUID


class RuleTreeRootNodeGroup private constructor(
    members: List<RuleTreeNode>,
) : RuleTreeNodeGroup(members) {

    class CreationResult(
        val group: RuleTreeRootNodeGroup,
        val nodes: List<RuleTreeNode>
    )

    companion object {

        fun create(
            domainId: DomainId,
            text: String,
            backgroundColor: Int
        ): CreationResult {
            val addRightButtonMarginEnd = Space(
                domainId = domainId,
                instanceId = InstanceId(UUID.randomUUID()),
                isVisible = false,
                scaleX = 0f
            )
            val addRightButton = RootAddRightButton(
                domainId = domainId,
                instanceId = InstanceId(UUID.randomUUID()),
                backgroundColor = backgroundColor,
                isVisible = false,
                scaleX = 0f
            )
            val body = RuleTreeTextNode(
                domainId = domainId,
                instanceId = InstanceId(UUID.randomUUID()),
                backgroundColor = backgroundColor,
                isClickable = true,
                text = text
            )

            val group = RuleTreeRootNodeGroup(
                members = listOf(body, addRightButton, addRightButtonMarginEnd)
            )

            return CreationResult(
                group = group,
                nodes = group.members
            )
        }
    }

    override fun copy(newNodes: Map<InstanceId, RuleTreeNode>): RuleTreeNodeGroup {
        val newMembers = mutableListOf<RuleTreeNode>()
        for (node in members) {
            newNodes[node.instanceId]?.let(newMembers::add)
        }
        return RuleTreeRootNodeGroup(
            members = newMembers
        )
    }

}

