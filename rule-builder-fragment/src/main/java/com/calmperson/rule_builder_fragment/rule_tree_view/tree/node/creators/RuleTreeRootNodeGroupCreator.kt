package com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.creators

import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.DomainId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.InstanceId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RootAddRightButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNode
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeTextNode
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.Space
import java.util.UUID


object RuleTreeRootNodeGroupCreator {

    class CreationResult(
        val nodes: List<RuleTreeNode>
    )

    fun create(
        domainId: DomainId,
        text: String,
        backgroundColor: Int
    ): CreationResult {
        val addRightButtonMarginEnd = Space(
            domainId = domainId,
            instanceId = InstanceId(UUID.randomUUID()),
            depth = 0,
            isVisible = false,
            scaleX = 0f
        )
        val addRightButton = RootAddRightButton(
            domainId = domainId,
            instanceId = InstanceId(UUID.randomUUID()),
            depth = 0,
            backgroundColor = backgroundColor,
            isVisible = false,
            scaleX = 0f
        )
        val body = RuleTreeTextNode(
            domainId = domainId,
            instanceId = InstanceId(UUID.randomUUID()),
            depth = 0,
            backgroundColor = backgroundColor,
            isClickable = true,
            text = text
        )

        return CreationResult(
            nodes = listOf(body, addRightButton, addRightButtonMarginEnd)
        )
    }

}

