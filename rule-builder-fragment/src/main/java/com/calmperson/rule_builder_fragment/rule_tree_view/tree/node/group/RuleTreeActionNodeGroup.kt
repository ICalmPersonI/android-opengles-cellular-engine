package com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.group

import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.ActionNodeAddRightButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.ActionNodeBody
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.AddLeftButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.DeleteButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.DomainId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.EditButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.InstanceId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNode
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.Space
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.parser.RuleTreeNodeDummy
import java.util.UUID

class RuleTreeActionNodeGroup private constructor(
    members: List<InstanceId>,
) : RuleTreeNodeGroup(members) {

    class CreationResult(
        val group: RuleTreeActionNodeGroup,
        val nodes: List<RuleTreeNodeDummy>
    )

    companion object {

        fun create(
            domainId: DomainId,
            text: String,
            backgroundColor: Int
        ): CreationResult {
            val addRightButtonMarginEndInstanceId = InstanceId(UUID.randomUUID())
            val addRightButtonMarginEnd = RuleTreeNodeDummy.RuleTreeIconNodeDummy { width, height, level ->
                Space(
                    domainId = domainId,
                    instanceId = addRightButtonMarginEndInstanceId,
                    width = width,
                    height = height,
                    level = level,
                    params = RuleTreeNode.Params(
                        isVisible = false,
                        scaleWidth = 0f
                    )
                )
            }
            val addRightButtonInstanceId = InstanceId(UUID.randomUUID())
            val addRightButton = RuleTreeNodeDummy.RuleTreeIconNodeDummy { width, height, level ->
                ActionNodeAddRightButton(
                    domainId = domainId,
                    instanceId = addRightButtonInstanceId,
                    width = width,
                    height = height,
                    level = level,
                    params = RuleTreeNode.Params(
                        isVisible = false,
                        scaleWidth = 0f,
                        backgroundColor = backgroundColor
                    )
                )
            }

            val bodyInstanceId = InstanceId(UUID.randomUUID())
            val body = RuleTreeNodeDummy.RuleTreeTextNodeDummy(text) { width, height, level ->
                ActionNodeBody(
                    domainId = domainId,
                    instanceId = bodyInstanceId,
                    width = width,
                    height = height,
                    level = level,
                    params = RuleTreeNode.Params(
                        backgroundColor = backgroundColor
                    ),
                    text = text
                )
            }

            val deleteButtonInstanceId = InstanceId(UUID.randomUUID())
            val deleteButton = RuleTreeNodeDummy.RuleTreeIconNodeDummy { width, height, level ->
                DeleteButton(
                    domainId = domainId,
                    instanceId = deleteButtonInstanceId,
                    width = width,
                    height = height,
                    level = level,
                    params = RuleTreeNode.Params(
                        isVisible = false,
                        scaleWidth = 0f,
                        backgroundColor = backgroundColor
                    )
                )
            }
            val editButtonInstanceId = InstanceId(UUID.randomUUID())
            val editButton = RuleTreeNodeDummy.RuleTreeIconNodeDummy { width, height, level ->
                EditButton(
                    domainId = domainId,
                    instanceId = editButtonInstanceId,
                    width = width,
                    height = height,
                    level = level,
                    params = RuleTreeNode.Params(
                        isVisible = false,
                        scaleWidth = 0f,
                        backgroundColor = backgroundColor
                    )
                )
            }

            val addLeftButtonInstanceId = InstanceId(UUID.randomUUID())
            val addLeftButton = RuleTreeNodeDummy.RuleTreeIconNodeDummy { width, height, level ->
                AddLeftButton(
                    domainId = domainId,
                    instanceId = addLeftButtonInstanceId,
                    width = width,
                    height = height,
                    level = level,
                    params = RuleTreeNode.Params(
                        isVisible = false,
                        scaleWidth = 0f,
                        backgroundColor = backgroundColor
                    )
                )
            }
            val addLeftButtonMarginStartInstanceId = InstanceId(UUID.randomUUID())
            val addLeftButtonMarginStart = RuleTreeNodeDummy.RuleTreeIconNodeDummy { width, height, level ->
                Space(
                    domainId = domainId,
                    instanceId = addLeftButtonMarginStartInstanceId,
                    width = width,
                    height = height,
                    level = level,
                    params = RuleTreeNode.Params(
                        isVisible = false,
                        scaleWidth = 0f
                    )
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

    override fun copy(): RuleTreeNodeGroup {
        return RuleTreeActionNodeGroup(members.toList())
    }


}