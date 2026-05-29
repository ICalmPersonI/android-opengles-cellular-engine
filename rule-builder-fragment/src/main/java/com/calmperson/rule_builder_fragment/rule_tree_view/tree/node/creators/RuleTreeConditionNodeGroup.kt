package com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.creators

import android.graphics.Color
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.RuleTree
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.AddLeftButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.Condition
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.DeleteButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.DomainId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.EditButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.ElseBranchAddRightButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.InstanceId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNode
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeTextNode
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.Space
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.ThenBranchAddRightButton
import java.util.UUID

class RuleTreeConditionNodeGroup private constructor(
    members: List<InstanceId>,
) : RuleTreeNodeGroup(members) {

    class CreationResult(
        val group: RuleTreeConditionNodeGroup,
        val then: List<RuleTree.NodeDummy>,
        val `else`: List<RuleTree.NodeDummy>,
    )

    companion object {

        fun create(
            domainId: DomainId,
            prefixText: String,
            conditionText: String,
            thenBranchText: String,
            elseBranchText: String,
            backgroundColor: Int,
        ): CreationResult {
            val thenBranchAddRightButtonMarginEndInstanceId = InstanceId(UUID.randomUUID())
            val thenBranchAddRightButtonMarginEnd = RuleTree.NodeDummy { width, height, padding, level ->
                Space(
                    domainId = domainId,
                    instanceId = thenBranchAddRightButtonMarginEndInstanceId,
                    width = width,
                    height = height,
                    padding = padding,
                    level = level,
                    isVisible = false,
                    scaleWidth = 0f,
                )
            }
            val thenBranchAddRightButtonInstanceId = InstanceId(UUID.randomUUID())
            val thenBranchAddRightButton = RuleTree.NodeDummy { width, height, padding, level ->
                ThenBranchAddRightButton(
                    domainId = domainId,
                    instanceId = thenBranchAddRightButtonInstanceId,
                    width = width,
                    height = height,
                    padding = padding,
                    level = level,
                    isVisible = false,
                    scaleWidth = 0f,
                    backgroundColor = backgroundColor
                )
            }

            val thenBranchRootInstanceId = InstanceId(UUID.randomUUID())
            val thenBranchRoot = RuleTree.NodeDummy(text = thenBranchText) { width, height, padding, level ->
                RuleTreeTextNode(
                    domainId = domainId,
                    instanceId = thenBranchRootInstanceId,
                    width = width,
                    height = height,
                    padding = padding,
                    level = level,
                    isClickable = false,
                    backgroundColor = Color.TRANSPARENT,
                    text = thenBranchText,
                )
            }

            val elseBranchAddRightButtonMarginEndInstanceId = InstanceId(UUID.randomUUID())
            val elseBranchAddRightButtonMarginEnd = RuleTree.NodeDummy { width, height, padding, level ->
                Space(
                    domainId = domainId,
                    instanceId = elseBranchAddRightButtonMarginEndInstanceId,
                    width = width,
                    height = height,
                    padding = padding,
                    level = level,
                    isVisible = false,
                    scaleWidth = 0f,
                )
            }
            val elseBranchAddRightButtonInstanceId = InstanceId(UUID.randomUUID())
            val elseBranchAddRightButton = RuleTree.NodeDummy { width, height, padding, level ->
                ElseBranchAddRightButton(
                    domainId = domainId,
                    instanceId = elseBranchAddRightButtonInstanceId,
                    width = width,
                    height = height,
                    padding = padding,
                    level = level,
                    isVisible = false,
                    scaleWidth = 0f,
                    backgroundColor = backgroundColor
                )
            }

            val elseBranchRootInstanceId = InstanceId(UUID.randomUUID())
            val elseBranchRoot = RuleTree.NodeDummy(text = elseBranchText) { width, height, padding, level ->
                RuleTreeTextNode(
                    domainId = domainId,
                    instanceId = elseBranchRootInstanceId,
                    width = width,
                    height = height,
                    padding = padding,
                    level = level,
                    isClickable = false,
                    backgroundColor = Color.TRANSPARENT,
                    text = elseBranchText,
                )
            }

            val prefixInstanceId = InstanceId(UUID.randomUUID())
            val prefix = RuleTree.NodeDummy(text = prefixText) { width, height, padding, level ->
                RuleTreeTextNode(
                    domainId = domainId,
                    instanceId = prefixInstanceId,
                    width = width,
                    height = height,
                    padding = padding,
                    level = level,
                    isClickable = false,
                    backgroundColor = Color.TRANSPARENT,
                    text = prefixText,
                )
            }

            val deleteButtonInstanceId = InstanceId(UUID.randomUUID())
            val deleteButton = RuleTree.NodeDummy { width, height, padding, level ->
                DeleteButton(
                    domainId = domainId,
                    instanceId = deleteButtonInstanceId,
                    width = width,
                    height = height,
                    padding = padding,
                    level = level,
                    isVisible = false,
                    scaleWidth = 0f,
                    backgroundColor = backgroundColor
                )
            }
            val editButtonInstanceId = InstanceId(UUID.randomUUID())
            val editButton = RuleTree.NodeDummy { width, height, padding, level ->
                EditButton(
                    domainId = domainId,
                    instanceId = editButtonInstanceId,
                    width = width,
                    height = height,
                    padding = padding,
                    level = level,
                    isVisible = false,
                    scaleWidth = 0f,
                    backgroundColor = backgroundColor
                )
            }

            val addLeftButtonInstanceId = InstanceId(UUID.randomUUID())
            val addLeftButton = RuleTree.NodeDummy { width, height, padding, level ->
                AddLeftButton(
                    domainId = domainId,
                    instanceId = addLeftButtonInstanceId,
                    width = width,
                    height = height,
                    padding = padding,
                    level = level,
                    isVisible = false,
                    scaleWidth = 0f,
                    backgroundColor = backgroundColor
                )
            }
            val addLeftButtonMarginStartInstanceId = InstanceId(UUID.randomUUID())
            val addLeftButtonMarginStart = RuleTree.NodeDummy { width, height, padding, level ->
                Space(
                    domainId = domainId,
                    instanceId = addLeftButtonMarginStartInstanceId,
                    width = width,
                    height = height,
                    padding = padding,
                    level = level,
                    isVisible = false,
                    scaleWidth = 0f,
                )
            }

            val conditionInstanceId = InstanceId(UUID.randomUUID())
            val condition = RuleTree.NodeDummy(text = conditionText) { width, height, padding, level ->
                Condition(
                    domainId = domainId,
                    instanceId = conditionInstanceId,
                    width = width,
                    height = height,
                    padding = padding,
                    level = level,
                    text = conditionText,
                    backgroundColor = backgroundColor,

                    prefixId = prefixInstanceId,
                    thenBranchRootId = thenBranchRootInstanceId,
                    elseBranchRootId = elseBranchRootInstanceId
                )
            }


            val group = RuleTreeConditionNodeGroup(
                members = listOf(
                    addLeftButtonMarginStartInstanceId, addLeftButtonInstanceId,
                    editButtonInstanceId, deleteButtonInstanceId,
                    prefixInstanceId, conditionInstanceId,
                    thenBranchRootInstanceId, thenBranchAddRightButtonInstanceId, thenBranchAddRightButtonMarginEndInstanceId,
                    elseBranchRootInstanceId, elseBranchAddRightButtonInstanceId, elseBranchAddRightButtonMarginEndInstanceId
                )
            )


            return CreationResult(
                group = group,
                then = listOf(
                    addLeftButtonMarginStart, addLeftButton,
                    editButton, deleteButton,
                    prefix, condition,
                    thenBranchRoot, thenBranchAddRightButton, thenBranchAddRightButtonMarginEnd
                ),
                `else` = listOf(
                    elseBranchRoot, elseBranchAddRightButton, elseBranchAddRightButtonMarginEnd
                ),
            )
        }
    }

    override fun copy(nodes: Map<InstanceId, RuleTreeNode>): RuleTreeNodeGroup {
        return RuleTreeConditionNodeGroup(
            members = members.map { instanceId ->
                nodes.getValue(instanceId).instanceId
            }
        )
    }

}
