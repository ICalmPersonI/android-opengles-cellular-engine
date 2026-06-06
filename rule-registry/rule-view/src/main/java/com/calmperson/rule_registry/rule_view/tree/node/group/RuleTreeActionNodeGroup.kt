package com.calmperson.rule_registry.rule_view.tree.node.group

import androidx.annotation.StringRes
import com.calmperson.resources.R
import com.calmperson.rule_registry.rule_view.tree.node.DomainId
import com.calmperson.rule_registry.rule_view.tree.node.InstanceId
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType.*
import com.calmperson.rule_registry.rule_view.tree.parser.RuleTreeNodeFactory

internal class RuleTreeActionNodeGroup private constructor(
    members: List<InstanceId>,
) : RuleTreeNodeGroup(members) {

    class CreationResult(
        val group: RuleTreeActionNodeGroup,
        val nodes: List<RuleTreeNodeFactory>
    )

    companion object {

        fun create(
            domainId: DomainId,
            @StringRes textResId: Int,
            textArgs: Any? = null
        ): CreationResult {
            val addRightButtonMarginEndInstanceId = InstanceId.next()
            val addRightButtonMarginEnd = RuleTreeNodeFactory { level ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = addRightButtonMarginEndInstanceId,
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
            val addRightButtonInstanceId = InstanceId.next()
            val addRightButton = RuleTreeNodeFactory { level ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = addRightButtonInstanceId,
                    type = ActionNodeAddRightIconButton(),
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

            val bodyInstanceId = InstanceId.next()
            val body = RuleTreeNodeFactory { level ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = bodyInstanceId,
                    type = ActionNodeBody(),
                    level = level.toFloat(),
                    textResId = textResId,
                    textArgs = textArgs,
                    contentDescriptionResId = textResId,
                    contentDescriptionArgs = textArgs,
                    drawableResId = null,
                    hasBackgroundColor = true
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
                    type = ActionNodeAddLeftIconButton(),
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
                    editButton, deleteButton,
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