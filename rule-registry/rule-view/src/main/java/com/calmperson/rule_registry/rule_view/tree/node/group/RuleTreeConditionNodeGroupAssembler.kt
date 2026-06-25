package com.calmperson.rule_registry.rule_view.tree.node.group

import androidx.annotation.StringRes
import com.calmperson.resources.R
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeConditionNode
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType.*
import com.calmperson.rule_registry.rule_view.tree.parser.RuleTreeNodeFactory

internal class RuleTreeConditionNodeGroupAssembler {

    class Group(
        val then: List<RuleTreeNodeFactory>,
        val `else`: List<RuleTreeNodeFactory>,
    )

    companion object {

        fun assemble(
            domainId: Long,
            @StringRes conditionResId: Int,
            conditionArgs: Any? = null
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
                    textArgs = null,
                    contentDescriptionArgs = null,
                    hasBackgroundColor = false
                )
            }

            val addLeftButton = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    domainId = domainId,
                    index = index,
                    type = ConditionNodeAddLeftIconButton(),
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

            val swapBranchesButton = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    domainId = domainId,
                    index = index,
                    type = SwapBranchesIconButton(),
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    contentDescriptionResId = R.string.node_swap_branches,
                    drawableResId = R.drawable.swap_vertical,
                    hasBackgroundColor = true
                )
            }


            val prefixIndex = LazyRef<Int>()
            val prefix = RuleTreeNodeFactory { level, index ->
                prefixIndex.set(index)

                RuleTreeNode(
                    domainId = domainId,
                    index = index,
                    type = ConditionNodePrefix(),
                    level = level.toFloat(),
                    isClickable = false,
                    textResId = R.string.begin_condition_node,
                    contentDescriptionResId = R.string.begin_condition_node,
                    hasBackgroundColor = false
                )
            }


            val thenBranchRootIndex = LazyRef<Int>()
            val thenBranchRoot = RuleTreeNodeFactory { level, index ->
                thenBranchRootIndex.set(index)

                RuleTreeNode(
                    domainId = domainId,
                    index = index,
                    type = ConditionNodeThenBranchRoot(),
                    level = level.toFloat(),
                    isClickable = false,
                    textResId = R.string.then_branch,
                    contentDescriptionResId = R.string.then_branch,
                    hasBackgroundColor = false
                )
            }

            val thenBranchAddRightButton = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    domainId = domainId,
                    index = index,
                    type = ConditionNodeThenBranchRootAddRightIconButton(),
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    contentDescriptionResId = R.string.node_add_right,
                    drawableResId = R.drawable.plus,
                    hasBackgroundColor = true
                )
            }

            val thenBranchAddRightButtonMarginEnd = RuleTreeNodeFactory { level, index ->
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


            val elseBranchRootIndex = LazyRef<Int>()
            val elseBranchRoot = RuleTreeNodeFactory { level, index ->
                elseBranchRootIndex.set(index)

                RuleTreeNode(
                    domainId = domainId,
                    index = index,
                    type = ConditionNodeElseBranchRoot(),
                    level = level.toFloat(),
                    isClickable = false,
                    textResId = R.string.else_branch,
                    contentDescriptionResId = R.string.else_branch,
                    hasBackgroundColor = false
                )
            }

            val elseBranchAddRightButton = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    domainId = domainId,
                    index = index,
                    type = ConditionNodeElseBranchRootAddRightIconButton(),
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    contentDescriptionResId = R.string.node_add_right,
                    drawableResId = R.drawable.plus,
                    hasBackgroundColor = true
                )
            }

            val elseBranchAddRightButtonMarginEnd = RuleTreeNodeFactory { level, index ->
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



            val conditionNodeBody = RuleTreeNodeFactory { level, index ->
                RuleTreeConditionNode(
                    domainId = domainId,
                    index = index,
                    type = ConditionNodeBody(),
                    level = level.toFloat(),
                    textRedId = conditionResId,
                    textArgs = conditionArgs,
                    contentDescriptionResId = conditionResId,
                    contentDescriptionArgs = conditionArgs,

                    prefixNodeIndex = prefixIndex,
                    thenBranchRootNodeIndex = thenBranchRootIndex,
                    elseBranchRootNodeIndex = elseBranchRootIndex
                )
            }



            return Group(
                then = listOf(
                    addLeftButtonMarginStart, addLeftButton,
                    editButton, deleteButton, swapBranchesButton,
                    prefix, conditionNodeBody,
                    thenBranchRoot, thenBranchAddRightButton, thenBranchAddRightButtonMarginEnd
                ),
                `else` = listOf(
                    elseBranchRoot, elseBranchAddRightButton, elseBranchAddRightButtonMarginEnd
                )
            )
        }
    }

}
