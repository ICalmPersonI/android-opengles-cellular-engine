package com.calmperson.rule_registry.rule_view.tree.node.group

import androidx.annotation.StringRes
import com.calmperson.resources.R
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeConditionNode
import com.calmperson.rule_registry.rule_view.tree.node.DomainId
import com.calmperson.rule_registry.rule_view.tree.node.InstanceId
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType.*
import com.calmperson.rule_registry.rule_view.tree.parser.RuleTreeNodeFactory

internal class RuleTreeConditionNodeGroup private constructor(
    members: List<InstanceId>,
) : RuleTreeNodeGroup(members) {

    class CreationResult(
        val group: RuleTreeConditionNodeGroup,
        val then: List<RuleTreeNodeFactory>,
        val `else`: List<RuleTreeNodeFactory>,
    )

    companion object {

        fun create(
            domainId: DomainId,
            @StringRes conditionResId: Int,
            conditionArgs: Any? = null
        ): CreationResult {
            val thenBranchAddRightButtonMarginEndInstanceId = InstanceId.next()
            val thenBranchAddRightButtonMarginEnd = RuleTreeNodeFactory { level ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = thenBranchAddRightButtonMarginEndInstanceId,
                    type = Space(),
                    level = level.toFloat(),
                    isClickable = false,
                    isVisible = false,
                    scaleWidth = 0f,
                    textResId = null,
                    textArgs = null,
                    contentDescriptionResId = null,
                    contentDescriptionArgs = null,
                    drawableResId = null,
                    hasBackgroundColor = false
                )
            }
            val thenBranchAddRightButtonInstanceId = InstanceId.next()
            val thenBranchAddRightButton = RuleTreeNodeFactory { level ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = thenBranchAddRightButtonInstanceId,
                    type = ConditionNodeThenBranchRootAddRightIconButton(),
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    textResId = null,
                    textArgs = null,
                    contentDescriptionResId = R.string.node_add_right,
                    contentDescriptionArgs = null,
                    drawableResId = R.drawable.plus,
                    hasBackgroundColor = true
                )
            }

            val thenBranchRootInstanceId = InstanceId.next()
            val thenBranchRoot = RuleTreeNodeFactory { level ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = thenBranchRootInstanceId,
                    type = ConditionNodeThenBranchRoot(),
                    level = level.toFloat(),
                    isClickable = false,
                    textResId = R.string.then_branch,
                    textArgs = null,
                    contentDescriptionResId = R.string.then_branch,
                    contentDescriptionArgs = null,
                    drawableResId = null,
                    hasBackgroundColor = false
                )
            }

            val elseBranchAddRightButtonMarginEndInstanceId = InstanceId.next()
            val elseBranchAddRightButtonMarginEnd = RuleTreeNodeFactory { level ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = elseBranchAddRightButtonMarginEndInstanceId,
                    type = Space(),
                    level = level.toFloat(),
                    isClickable = false,
                    isVisible = false,
                    scaleWidth = 0f,
                    textResId = null,
                    textArgs = null,
                    contentDescriptionResId = null,
                    contentDescriptionArgs = null,
                    drawableResId = null,
                    hasBackgroundColor = false
                )
            }
            val elseBranchAddRightButtonInstanceId = InstanceId.next()
            val elseBranchAddRightButton = RuleTreeNodeFactory { level ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = elseBranchAddRightButtonInstanceId,
                    type = ConditionNodeElseBranchRootAddRightIconButton(),
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    textResId = null,
                    textArgs = null,
                    contentDescriptionResId = R.string.node_add_right,
                    contentDescriptionArgs = null,
                    drawableResId = R.drawable.plus,
                    hasBackgroundColor = true
                )
            }

            val elseBranchRootInstanceId = InstanceId.next()
            val elseBranchRoot = RuleTreeNodeFactory { level ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = elseBranchRootInstanceId,
                    type = ConditionNodeElseBranchRoot(),
                    level = level.toFloat(),
                    isClickable = false,
                    textResId = R.string.else_branch,
                    textArgs = null,
                    contentDescriptionResId = R.string.else_branch,
                    contentDescriptionArgs = null,
                    drawableResId = null,
                    hasBackgroundColor = false
                )
            }

            val prefixInstanceId = InstanceId.next()
            val prefix = RuleTreeNodeFactory { level ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = prefixInstanceId,
                    type = ConditionNodePrefix(),
                    level = level.toFloat(),
                    isClickable = false,
                    textResId = R.string.begin_condition_node,
                    textArgs = null,
                    contentDescriptionResId = R.string.begin_condition_node,
                    contentDescriptionArgs = null,
                    drawableResId = null,
                    hasBackgroundColor = false
                )
            }

            val deleteButtonInstanceId = InstanceId.next()
            val deleteButton = RuleTreeNodeFactory { level ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = deleteButtonInstanceId,
                    type = DeleteIconButton(),
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    textResId = null,
                    textArgs = null,
                    contentDescriptionResId = R.string.node_delete,
                    contentDescriptionArgs = null,
                    drawableResId = R.drawable.trash,
                    hasBackgroundColor = true
                )
            }
            val editButtonInstanceId = InstanceId.next()
            val editButton = RuleTreeNodeFactory { level ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = editButtonInstanceId,
                    type = EditIconButton(),
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    textResId = null,
                    textArgs = null,
                    contentDescriptionResId = R.string.node_replace,
                    contentDescriptionArgs = null,
                    drawableResId = R.drawable.pencil,
                    hasBackgroundColor = true
                )
            }

            val addLeftButtonInstanceId = InstanceId.next()
            val addLeftButton = RuleTreeNodeFactory { level ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = addLeftButtonInstanceId,
                    type = ConditionNodeAddLeftIconButton(),
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    textResId = null,
                    textArgs = null,
                    contentDescriptionResId = R.string.node_add_left,
                    contentDescriptionArgs = null,
                    drawableResId = R.drawable.plus,
                    hasBackgroundColor = true
                )
            }
            val addLeftButtonMarginStartInstanceId = InstanceId.next()
            val addLeftButtonMarginStart = RuleTreeNodeFactory { level ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = addLeftButtonMarginStartInstanceId,
                    type = Space(),
                    level = level.toFloat(),
                    isClickable = false,
                    isVisible = false,
                    scaleWidth = 0f,
                    textResId = null,
                    textArgs = null,
                    contentDescriptionResId = null,
                    contentDescriptionArgs = null,
                    drawableResId = null,
                    hasBackgroundColor = false
                )
            }

            val conditionInstanceId = InstanceId.next()
            val conditionNodeBody = RuleTreeNodeFactory { level ->
                RuleTreeConditionNode(
                    domainId = domainId,
                    instanceId = conditionInstanceId,
                    type = ConditionNodeBody(),
                    level = level.toFloat(),
                    textRedId = conditionResId,
                    textArgs = conditionArgs,
                    contentDescriptionResId = conditionResId,
                    contentDescriptionArgs = conditionArgs,
                    drawableResId = null,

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
