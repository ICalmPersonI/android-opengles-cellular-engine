package com.calmperson.rule_registry.rule_view.tree.node.group

import androidx.annotation.StringRes
import com.calmperson.resources.R
import com.calmperson.rule_registry.rule_view.tree.node.DomainId
import com.calmperson.rule_registry.rule_view.tree.node.InstanceId
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType.*
import com.calmperson.rule_registry.rule_view.tree.parser.RuleTreeNodeFactory

internal class RuleTreeActionNodeAssembler {

    class Group(
        val nodes: List<RuleTreeNodeFactory>
    )

    companion object {

        fun assemble(
            domainId: DomainId,
            @StringRes textResId: Int,
            textArgs: Any? = null
        ): Group {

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
                    hasBackgroundColor = false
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
                    contentDescriptionResId = R.string.node_add_left,
                    drawableResId = R.drawable.plus,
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
                    contentDescriptionResId = R.string.node_replace,
                    drawableResId = R.drawable.pencil,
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
                    contentDescriptionResId = R.string.node_delete,
                    drawableResId = R.drawable.trash,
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
                    hasBackgroundColor = true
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
                    contentDescriptionResId = R.string.node_add_right,
                    drawableResId = R.drawable.plus,
                    hasBackgroundColor = true
                )
            }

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
                    hasBackgroundColor = false
                )
            }

            return Group(
                nodes = listOf(
                    addLeftButtonMarginStart, addLeftButton,
                    editButton, deleteButton,
                    body,
                    addRightButton, addRightButtonMarginEnd
                )
            )
        }
    }

}