package com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.creators

import com.calmperson.rule_builder_fragment.rule_tree_view.tree.RuleTree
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
    members: List<InstanceId>,
) : RuleTreeNodeGroup(members) {

    class CreationResult(
        val group: RuleTreeActionNodeGroup,
        val nodes: List<RuleTree.NodeDummy>
    )

    companion object {

        fun create(
            domainId: DomainId,
            text: String,
            backgroundColor: Int
        ): CreationResult {
            val addRightButtonMarginEndInstanceId = InstanceId(UUID.randomUUID())
            val addRightButtonMarginEnd = RuleTree.NodeDummy { level, width, height ->
                Space(
                    domainId = domainId,
                    instanceId = addRightButtonMarginEndInstanceId,
                    isVisible = false,
                    level = level,
                    width = width,
                    height = height,
                    scaleX = 0f,
                )
            }
            val addRightButtonInstanceId = InstanceId(UUID.randomUUID())
            val addRightButton = RuleTree.NodeDummy { level, width, height ->
                ActionNodeAddRightButton(
                    domainId = domainId,
                    instanceId = addRightButtonInstanceId,
                    isVisible = false,
                    level = level,
                    width = width,
                    height = height,
                    scaleX = 0f,
                    backgroundColor = backgroundColor
                )
            }

            val bodyInstanceId = InstanceId(UUID.randomUUID())
            val body = RuleTree.NodeDummy(text = text) { level, width, height ->
                RuleTreeTextNode(
                    domainId = domainId,
                    instanceId = bodyInstanceId,
                    level = level,
                    width = width,
                    height = height,
                    backgroundColor = backgroundColor,
                    isClickable = true,
                    text = text
                )
            }

            val deleteButtonInstanceId = InstanceId(UUID.randomUUID())
            val deleteButton = RuleTree.NodeDummy { level, width, height ->
                DeleteButton(
                    domainId = domainId,
                    instanceId = deleteButtonInstanceId,
                    isVisible = false,
                    level = level,
                    width = width,
                    height = height,
                    scaleX = 0f,
                    backgroundColor = backgroundColor
                )
            }
            val editButtonInstanceId = InstanceId(UUID.randomUUID())
            val editButton = RuleTree.NodeDummy { level, width, height ->
                EditButton(
                    domainId = domainId,
                    instanceId = editButtonInstanceId,
                    isVisible = false,
                    level = level,
                    width = width,
                    height = height,
                    scaleX = 0f,
                    backgroundColor = backgroundColor
                )
            }

            val addLeftButtonInstanceId = InstanceId(UUID.randomUUID())
            val addLeftButton = RuleTree.NodeDummy { level, width, height ->
                AddLeftButton(
                    domainId = domainId,
                    instanceId = addLeftButtonInstanceId,
                    isVisible = false,
                    level = level,
                    width = width,
                    height = height,
                    scaleX = 0f,
                    backgroundColor = backgroundColor
                )
            }
            val addLeftButtonMarginStartInstanceId = InstanceId(UUID.randomUUID())
            val addLeftButtonMarginStart = RuleTree.NodeDummy { level, width, height ->
                Space(
                    domainId = domainId,
                    instanceId = addLeftButtonMarginStartInstanceId,
                    isVisible = false,
                    level = level,
                    width = width,
                    height = height,
                    scaleX = 0f,
                )
            }

            val group = RuleTreeActionNodeGroup(
                members = listOf(
                    addLeftButtonMarginStartInstanceId, addLeftButtonInstanceId,
                    deleteButtonInstanceId, editButtonInstanceId,
                    bodyInstanceId,
                    addRightButtonInstanceId, addRightButtonMarginEndInstanceId
                )
            )

            return CreationResult(
                group = group,
                nodes = listOf(
                    addLeftButtonMarginStart, addLeftButton,
                    deleteButton, editButton,
                    body,
                    addRightButton, addRightButtonMarginEnd
                )
            )
        }
    }

    override fun copy(nodes: Map<InstanceId, RuleTreeNode>): RuleTreeNodeGroup {
        return RuleTreeActionNodeGroup(
            members = members.map { instanceId ->
                nodes.getValue(instanceId).instanceId
            }
        )
    }


}