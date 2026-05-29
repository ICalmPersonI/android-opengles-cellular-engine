package com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.creators

import com.calmperson.rule_builder_fragment.rule_tree_view.tree.RuleTree
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.DomainId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.InstanceId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RootAddRightButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNode
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeTextNode
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.Space
import java.util.UUID


class RuleTreeRootNodeGroup private constructor(
    members: List<InstanceId>,
) : RuleTreeNodeGroup(members) {

    class CreationResult(
        val group: RuleTreeRootNodeGroup,
        val nodes: List<RuleTree.NodeDummy>
    )

    companion object {

        fun create(
            domainId: DomainId,
            text: String,
            backgroundColor: Int
        ): CreationResult {
            val addRightButtonMarginEndInstanceId = InstanceId(UUID.randomUUID())
            val addRightButtonMarginEnd = RuleTree.NodeDummy { width, height, padding, level ->
                Space(
                    domainId = domainId,
                    instanceId = addRightButtonMarginEndInstanceId,
                    width = width,
                    height = height,
                    padding = padding,
                    level = level,
                    isVisible = false,
                    scaleWidth = 0f,
                )
            }
            val addRightButtonInstanceId = InstanceId(UUID.randomUUID())
            val addRightButton = RuleTree.NodeDummy { width, height, padding, level ->
                RootAddRightButton(
                    domainId = domainId,
                    instanceId = addRightButtonInstanceId,
                    width = width,
                    height = height,
                    padding = padding,
                    level = level,
                    isVisible = false,
                    scaleWidth = 0f,
                    backgroundColor = backgroundColor
                )
            }
            val bodyInstanceId = InstanceId(UUID.randomUUID())
            val body = RuleTree.NodeDummy(text = text) { width, height, padding, level ->
                RuleTreeTextNode(
                    domainId = domainId,
                    instanceId = bodyInstanceId,
                    width = width,
                    height = height,
                    padding = padding,
                    level = level,
                    backgroundColor = backgroundColor,
                    isClickable = true,
                    text = text
                )
            }

            val group = RuleTreeRootNodeGroup(
                members = listOf(
                    bodyInstanceId,
                    addRightButtonInstanceId,
                    addRightButtonMarginEndInstanceId
                )
            )

            return CreationResult(
                group = group,
                nodes = listOf(body, addRightButton, addRightButtonMarginEnd)
            )
        }
    }

    override fun copy(nodes: Map<InstanceId, RuleTreeNode>): RuleTreeNodeGroup {
        return RuleTreeRootNodeGroup(
            members = members.map { instanceId ->
                nodes.getValue(instanceId).instanceId
            }
        )
    }

}

