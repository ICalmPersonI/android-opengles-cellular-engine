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

object RuleTreeActionNodeGroupCreator {

    class CreationResult(
        val nodes: List<RuleTreeNode>
    )

    fun create(
        domainId: DomainId,
        text: String,
        backgroundColor: Int,
        depth: Int
    ): CreationResult {
        val addRightButtonMarginEnd = Space(
            domainId = domainId,
            instanceId = InstanceId(UUID.randomUUID()),
            depth = depth,
            isVisible = false,
            scaleX = 0f
        )
        val addRightButton = ActionNodeAddRightButton(
            domainId = domainId,
            instanceId = InstanceId(UUID.randomUUID()),
            depth = depth,
            backgroundColor = backgroundColor,
            isVisible = false,
            scaleX = 0f
        )

        val body = RuleTreeTextNode(
            domainId = domainId,
            instanceId = InstanceId(UUID.randomUUID()),
            depth = depth,
            text = text,
            backgroundColor = backgroundColor,
            isClickable = true
        )

        val deleteButton = DeleteButton(
            domainId = domainId,
            instanceId = InstanceId(UUID.randomUUID()),
            depth = depth,
            backgroundColor = backgroundColor,
            isVisible = false,
            scaleX = 0f
        )
        val editButton = EditButton(
            domainId = domainId,
            instanceId = InstanceId(UUID.randomUUID()),
            depth = depth,
            backgroundColor = backgroundColor,
            isVisible = false,
            scaleX = 0f
        )

        val addLeftButton = AddLeftButton(
            domainId = domainId,
            instanceId = InstanceId(UUID.randomUUID()),
            depth = depth,
            backgroundColor = backgroundColor,
            isVisible = false,
            scaleX = 0f
        )
        val addLeftButtonMarginStart = Space(
            domainId = domainId,
            instanceId = InstanceId(UUID.randomUUID()),
            depth = depth,
            isVisible = false,
            scaleX = 0f
        )

        return CreationResult(
            nodes = listOf(
                addLeftButtonMarginStart, addLeftButton,
                deleteButton, editButton,
                body,
                addRightButton, addRightButtonMarginEnd
            )
        )
    }


}