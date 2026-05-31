package com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.group

import android.graphics.Color
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.AddLeftButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.ConditionNodeBody
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.ConditionNodeBodyPrefix
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.DeleteButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.DomainId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.EditButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.ElseBranchAddRightButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.ElseBranchRoot
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.InstanceId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNode
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.Space
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.ThenBranchAddRightButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.ThenBranchRoot
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.parser.RuleTreeNodeDummy
import java.util.UUID

class RuleTreeConditionNodeGroup private constructor(
    members: List<InstanceId>,
) : RuleTreeNodeGroup(members) {

    class CreationResult(
        val group: RuleTreeConditionNodeGroup,
        val then: List<RuleTreeNodeDummy>,
        val `else`: List<RuleTreeNodeDummy>,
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
            val thenBranchAddRightButtonMarginEnd = RuleTreeNodeDummy.RuleTreeIconNodeDummy { width, height, level ->
                    Space(
                        domainId = domainId,
                        instanceId = thenBranchAddRightButtonMarginEndInstanceId,
                        width = width,
                        height = height,
                        level = level,
                        params = RuleTreeNode.Params(
                            isVisible = false,
                            scaleWidth = 0f
                        )
                    )
                }
            val thenBranchAddRightButtonInstanceId = InstanceId(UUID.randomUUID())
            val thenBranchAddRightButton = RuleTreeNodeDummy.RuleTreeIconNodeDummy { width, height, level ->
                ThenBranchAddRightButton(
                    domainId = domainId,
                    instanceId = thenBranchAddRightButtonInstanceId,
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

            val thenBranchRootInstanceId = InstanceId(UUID.randomUUID())
            val thenBranchRoot = RuleTreeNodeDummy.RuleTreeTextNodeDummy(thenBranchText) { width, height, level ->
                ThenBranchRoot(
                    domainId = domainId,
                    instanceId = thenBranchRootInstanceId,
                    width = width,
                    height = height,
                    level = level,
                    params = RuleTreeNode.Params(
                        isClickable = false,
                        backgroundColor = Color.TRANSPARENT
                    ),
                    text = thenBranchText,
                )
            }

            val elseBranchAddRightButtonMarginEndInstanceId = InstanceId(UUID.randomUUID())
            val elseBranchAddRightButtonMarginEnd = RuleTreeNodeDummy.RuleTreeIconNodeDummy { width, height, level ->
                Space(
                    domainId = domainId,
                    instanceId = elseBranchAddRightButtonMarginEndInstanceId,
                    width = width,
                    height = height,
                    level = level,
                    params = RuleTreeNode.Params(
                        isVisible = false,
                        scaleWidth = 0f
                    )
                )
            }
            val elseBranchAddRightButtonInstanceId = InstanceId(UUID.randomUUID())
            val elseBranchAddRightButton = RuleTreeNodeDummy.RuleTreeIconNodeDummy { width, height, level ->
                ElseBranchAddRightButton(
                    domainId = domainId,
                    instanceId = elseBranchAddRightButtonInstanceId,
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

            val elseBranchRootInstanceId = InstanceId(UUID.randomUUID())
            val elseBranchRoot = RuleTreeNodeDummy.RuleTreeTextNodeDummy(elseBranchText) { width, height, level ->
                ElseBranchRoot(
                    domainId = domainId,
                    instanceId = elseBranchRootInstanceId,
                    width = width,
                    height = height,
                    level = level,
                    params = RuleTreeNode.Params(
                        isClickable = false,
                        backgroundColor = Color.TRANSPARENT
                    ),
                    text = elseBranchText,
                )
            }

            val prefixInstanceId = InstanceId(UUID.randomUUID())
            val prefix = RuleTreeNodeDummy.RuleTreeTextNodeDummy(prefixText) { width, height, level ->
                ConditionNodeBodyPrefix(
                    domainId = domainId,
                    instanceId = prefixInstanceId,
                    width = width,
                    height = height,
                    level = level,
                    params = RuleTreeNode.Params(
                        isClickable = false,
                        backgroundColor = Color.TRANSPARENT
                    ),
                    text = prefixText,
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

            val conditionInstanceId = InstanceId(UUID.randomUUID())
            val conditionNodeBody = RuleTreeNodeDummy.RuleTreeTextNodeDummy(text = conditionText) { width, height, level ->
                ConditionNodeBody(
                    domainId = domainId,
                    instanceId = conditionInstanceId,
                    width = width,
                    height = height,
                    level = level,
                    params = RuleTreeNode.Params(
                        backgroundColor = backgroundColor
                    ),
                    text = conditionText,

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
                    prefix, conditionNodeBody,
                    thenBranchRoot, thenBranchAddRightButton, thenBranchAddRightButtonMarginEnd
                ),
                `else` = listOf(
                    elseBranchRoot, elseBranchAddRightButton, elseBranchAddRightButtonMarginEnd
                ),
            )
        }
    }

    override fun copy(): RuleTreeNodeGroup {
        return RuleTreeConditionNodeGroup(members.toList())
    }

}
