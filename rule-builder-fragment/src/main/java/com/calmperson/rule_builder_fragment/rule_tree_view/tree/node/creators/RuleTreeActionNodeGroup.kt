package com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.creators

import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.ActionNodeAddRightButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.AddLeftButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.DeleteButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.DomainId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.EditButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.InstanceId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNode
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeTextNode
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.Space
import java.util.UUID

class RuleTreeActionNodeGroup private constructor(
    members: List<RuleTreeNode>,
) : RuleTreeNodeGroup(members) {

    class CreationResult(
        val group: RuleTreeActionNodeGroup,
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
            val addRightButton = ActionNodeAddRightButton(
                domainId = domainId,
                instanceId = InstanceId(UUID.randomUUID()),
                backgroundColor = backgroundColor,
                isVisible = false,
                scaleX = 0f
            )

            val body = RuleTreeTextNode(
                domainId = domainId,
                instanceId = InstanceId(UUID.randomUUID()),
                text = text,
                backgroundColor = backgroundColor,
                isClickable = true
            )

            val deleteButton = DeleteButton(
                domainId = domainId,
                instanceId = InstanceId(UUID.randomUUID()),
                backgroundColor = backgroundColor,
                isVisible = false,
                scaleX = 0f
            )
            val editButton = EditButton(
                domainId = domainId,
                instanceId = InstanceId(UUID.randomUUID()),
                backgroundColor = backgroundColor,
                isVisible = false,
                scaleX = 0f
            )

            val addLeftButton = AddLeftButton(
                domainId = domainId,
                instanceId = InstanceId(UUID.randomUUID()),
                backgroundColor = backgroundColor,
                isVisible = false,
                scaleX = 0f
            )
            val addLeftButtonMarginStart = Space(
                domainId = domainId,
                instanceId = InstanceId(UUID.randomUUID()),
                isVisible = false,
                scaleX = 0f
            )

            val group = RuleTreeActionNodeGroup(
                members = listOf(
                    addLeftButtonMarginStart, addLeftButton,
                    deleteButton, editButton,
                    body,
                    addRightButton, addRightButtonMarginEnd
                )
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
        return RuleTreeActionNodeGroup(
            members = newMembers
        )
    }


}