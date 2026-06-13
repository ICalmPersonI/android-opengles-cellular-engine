package com.calmperson.rule_registry.rule_view.tree.node.group

import androidx.annotation.StringRes
import com.calmperson.resources.R
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType.*
import com.calmperson.rule_registry.rule_view.tree.parser.RuleTreeNodeFactory

internal class RuleTreeActionNodeAssembler {

    class Group(
        val nodes: List<RuleTreeNodeFactory>
    )

    companion object {

        fun assemble(
            domainId: Long,
            @StringRes textResId: Int,
            textArgs: Any? = null
        ): Group {

            val addLeftButtonMarginStart = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    domainId = domainId,
                    index = index,
                    type = Space(),
                    level = level.toFloat(),
                    isClickable = false,
                    isVisible = false,
                    scaleWidth = 0f,
                    hasBackgroundColor = false
                )
            }

            val addLeftButton = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    domainId = domainId,
                    type = ActionNodeAddLeftIconButton(),
                    index = index,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    contentDescriptionResId = R.string.node_add_left,
                    drawableResId = R.drawable.plus,
                    hasBackgroundColor = true
                )
            }


            val editButton = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    domainId = domainId,
                    index = index,
                    type = EditIconButton(),
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    contentDescriptionResId = R.string.node_replace,
                    drawableResId = R.drawable.pencil,
                    hasBackgroundColor = true
                )
            }

            val deleteButton = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    domainId = domainId,
                    index = index,
                    type = DeleteIconButton(),
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    contentDescriptionResId = R.string.node_delete,
                    drawableResId = R.drawable.trash,
                    hasBackgroundColor = true
                )
            }


            val body = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    domainId = domainId,
                    index = index,
                    type = ActionNodeBody(),
                    level = level.toFloat(),
                    textResId = textResId,
                    textArgs = textArgs,
                    contentDescriptionResId = textResId,
                    contentDescriptionArgs = textArgs,
                    hasBackgroundColor = true
                )
            }

            val addRightButton = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    domainId = domainId,
                    index = index,
                    type = ActionNodeAddRightIconButton(),
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    contentDescriptionResId = R.string.node_add_right,
                    drawableResId = R.drawable.plus,
                    hasBackgroundColor = true
                )
            }

            val addRightButtonMarginEnd = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    domainId = domainId,
                    index = index,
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