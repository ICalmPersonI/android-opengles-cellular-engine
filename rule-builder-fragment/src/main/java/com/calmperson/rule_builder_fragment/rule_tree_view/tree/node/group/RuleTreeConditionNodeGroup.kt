package com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.group

import com.calmperson.rule_builder_fragment.R
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeConditionNode
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.DomainId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.InstanceId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNode
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNodeType.*
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.parser.RuleTreeNodeDummy
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.parser.RuleTreeNodeDummy.*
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
            elseBranchText: String
        ): CreationResult {
            val thenBranchAddRightButtonMarginEndInstanceId = InstanceId(UUID.randomUUID())
            val thenBranchAddRightButtonMarginEnd = RuleTreeIconNodeDummy(
                domainId = domainId,
                type = Space()
            ) { level, width, height, _, _ ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = thenBranchAddRightButtonMarginEndInstanceId,
                    type = Space(),
                    width = width,
                    height = height,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    backgroundColor = null,
                    onBackgroundColor = null,
                    text = null,
                    drawableResId = null
                )
            }
            val thenBranchAddRightButtonInstanceId = InstanceId(UUID.randomUUID())
            val thenBranchAddRightButton = RuleTreeIconNodeDummy(
                domainId = domainId,
                type = ConditionNodeThenBranchRootAddRightButton()
            ) { level, width, height, backgroundColor, onBackgroundColor ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = thenBranchAddRightButtonInstanceId,
                    type = ConditionNodeThenBranchRootAddRightButton(),
                    width = width,
                    height = height,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    backgroundColor = backgroundColor,
                    onBackgroundColor = onBackgroundColor,
                    text = null,
                    drawableResId = R.drawable.plus
                )
            }

            val thenBranchRootInstanceId = InstanceId(UUID.randomUUID())
            val thenBranchRoot = RuleTreeTextNodeDummy(
                domainId = domainId,
                text = thenBranchText,
                type = ConditionNodeThenBranchRoot()
            ) { level, width, height, _, onBackgroundColor ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = thenBranchRootInstanceId,
                    type = ConditionNodeThenBranchRoot(),
                    width = width,
                    height = height,
                    level = level.toFloat(),
                    text = thenBranchText,
                    drawableResId = null,
                    backgroundColor = null,
                    onBackgroundColor = onBackgroundColor,
                    isClickable = false
                )
            }

            val elseBranchAddRightButtonMarginEndInstanceId = InstanceId(UUID.randomUUID())
            val elseBranchAddRightButtonMarginEnd = RuleTreeIconNodeDummy(
                domainId = domainId,
                type = Space()
            ) { level, width, height, _, _ ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = elseBranchAddRightButtonMarginEndInstanceId,
                    type = Space(),
                    width = width,
                    height = height,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    backgroundColor = null,
                    onBackgroundColor = null,
                    text = null,
                    drawableResId = null
                )
            }
            val elseBranchAddRightButtonInstanceId = InstanceId(UUID.randomUUID())
            val elseBranchAddRightButton = RuleTreeIconNodeDummy(
                domainId = domainId,
                type = ConditionNodeElseBranchRootAddRightButton()
            ) { level, width, height, backgroundColor, onBackgroundColor ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = elseBranchAddRightButtonInstanceId,
                    type = ConditionNodeElseBranchRootAddRightButton(),
                    width = width,
                    height = height,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    backgroundColor = backgroundColor,
                    onBackgroundColor = onBackgroundColor,
                    text = null,
                    drawableResId = R.drawable.plus
                )
            }

            val elseBranchRootInstanceId = InstanceId(UUID.randomUUID())
            val elseBranchRoot = RuleTreeTextNodeDummy(
                domainId = domainId,
                text = elseBranchText,
                type = ConditionNodeElseBranchRoot()
            ) { level, width, height, _, onBackgroundColor ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = elseBranchRootInstanceId,
                    type = ConditionNodeElseBranchRoot(),
                    width = width,
                    height = height,
                    level = level.toFloat(),
                    text = elseBranchText,
                    drawableResId = null,
                    backgroundColor = null,
                    onBackgroundColor = onBackgroundColor,
                    isClickable = false
                )
            }

            val prefixInstanceId = InstanceId(UUID.randomUUID())
            val prefix = RuleTreeTextNodeDummy(
                domainId = domainId,
                text = prefixText,
                type = ConditionNodePrefix()
            ) { level, width, height, _, onBackgroundColor ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = prefixInstanceId,
                    type = ConditionNodePrefix(),
                    width = width,
                    height = height,
                    level = level.toFloat(),
                    text = prefixText,
                    drawableResId = null,
                    backgroundColor = null,
                    onBackgroundColor = onBackgroundColor,
                    isClickable = false
                )
            }

            val deleteButtonInstanceId = InstanceId(UUID.randomUUID())
            val deleteButton = RuleTreeIconNodeDummy(
                domainId = domainId,
                type = DeleteButton()
            ) { level, width, height, backgroundColor, onBackgroundColor ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = deleteButtonInstanceId,
                    type = DeleteButton(),
                    width = width,
                    height = height,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    backgroundColor = backgroundColor,
                    onBackgroundColor = onBackgroundColor,
                    text = null,
                    drawableResId = R.drawable.trash
                )
            }
            val editButtonInstanceId = InstanceId(UUID.randomUUID())
            val editButton = RuleTreeIconNodeDummy(
                domainId = domainId,
                type = EditButton()
            ) { level, width, height, backgroundColor, onBackgroundColor ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = editButtonInstanceId,
                    type = EditButton(),
                    width = width,
                    height = height,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    backgroundColor = backgroundColor,
                    onBackgroundColor = onBackgroundColor,
                    text = null,
                    drawableResId = R.drawable.edit
                )
            }

            val addLeftButtonInstanceId = InstanceId(UUID.randomUUID())
            val addLeftButton = RuleTreeIconNodeDummy(
                domainId = domainId,
                type = ConditionNodeAddLeftButton()
            ) { level, width, height, backgroundColor, onBackgroundColor ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = addLeftButtonInstanceId,
                    type = ConditionNodeAddLeftButton(),
                    width = width,
                    height = height,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    backgroundColor = backgroundColor,
                    onBackgroundColor = onBackgroundColor,
                    text = null,
                    drawableResId = R.drawable.plus
                )
            }
            val addLeftButtonMarginStartInstanceId = InstanceId(UUID.randomUUID())
            val addLeftButtonMarginStart = RuleTreeIconNodeDummy(
                domainId = domainId,
                type = Space()
            ) { level, width, height, _, _ ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = addLeftButtonMarginStartInstanceId,
                    type = Space(),
                    width = width,
                    height = height,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    backgroundColor = null,
                    onBackgroundColor = null,
                    text = null,
                    drawableResId = null
                )
            }

            val conditionInstanceId = InstanceId(UUID.randomUUID())
            val conditionNodeBody = RuleTreeTextNodeDummy(
                domainId = domainId,
                text = conditionText,
                type = ConditionNodeBody()
            ) { level, width, height, backgroundColor, onBackgroundColor ->
                RuleTreeConditionNode(
                    domainId = domainId,
                    instanceId = conditionInstanceId,
                    type = ConditionNodeBody(),
                    width = width,
                    height = height,
                    level = level.toFloat(),
                    text = conditionText,
                    drawableResId = null,

                    backgroundColor = backgroundColor,
                    onBackgroundColor = onBackgroundColor,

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
