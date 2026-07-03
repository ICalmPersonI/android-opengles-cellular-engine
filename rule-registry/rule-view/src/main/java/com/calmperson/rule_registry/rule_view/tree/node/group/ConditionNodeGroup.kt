package com.calmperson.rule_registry.rule_view.tree.node.group

import androidx.annotation.StringRes
import com.calmperson.resources.R
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeConditionNode
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType.*
import com.calmperson.rule_registry.rule_view.tree.parser.RuleTreeNodeFactory
import it.unimi.dsi.fastutil.objects.ObjectList

internal class ConditionNodeGroup : NodeGroup {

    override val nodes: ObjectList<RuleTreeNode>
    override val body: RuleTreeNode
    override val errorMessage: RuleTreeNode
    override val showErrorMessageButton: RuleTreeNode

    val addLeftButtonMarginStart: RuleTreeNode
    val addLeftButton: RuleTreeNode

    val editButton: RuleTreeNode
    val deleteButton: RuleTreeNode
    val swapBranchesButton: RuleTreeNode

    val prefix: RuleTreeNode

    val thenBranchRoot: RuleTreeNode
    val thenBranchAddRightButton: RuleTreeNode
    val thenBranchAddRightButtonMarginEnd: RuleTreeNode

    val elseBranchRoot: RuleTreeNode
    val elseBranchAddRightButton: RuleTreeNode
    val elseBranchAddRightButtonMarginEnd: RuleTreeNode

    constructor(nodes: ObjectList<RuleTreeNode>) {
        this.nodes = nodes

        this.addLeftButtonMarginStart = nodes[0]
        this.addLeftButton = nodes[1]
        this.editButton = nodes[2]
        this.deleteButton = nodes[3]
        this.swapBranchesButton = nodes[4]
        this.showErrorMessageButton = nodes[5]
        this.errorMessage = nodes[6]
        this.prefix = nodes[7]
        this.body = nodes[8]
        this.thenBranchRoot = nodes[9]
        this.thenBranchAddRightButton = nodes[10]
        this.thenBranchAddRightButtonMarginEnd = nodes[11]
        this.elseBranchRoot = nodes[12]
        this.elseBranchAddRightButton = nodes[13]
        this.elseBranchAddRightButtonMarginEnd = nodes[14]
    }

    override fun expand() {
        addLeftButton.isVisible = true
        addLeftButton.scaleWidth = 1f

        editButton.isVisible = true
        editButton.scaleWidth = 1f

        deleteButton.isVisible = true
        deleteButton.scaleWidth = 1f

        swapBranchesButton.isVisible = true
        swapBranchesButton.scaleWidth = 1f

        thenBranchAddRightButton.isVisible = true
        thenBranchAddRightButton.scaleWidth = 1f

        elseBranchAddRightButton.isVisible = true
        elseBranchAddRightButton.scaleWidth = 1f

        showMargins()
    }

    override fun collapse() {
        addLeftButton.isVisible = false
        addLeftButton.scaleWidth = 0f

        editButton.isVisible = false
        editButton.scaleWidth = 0f

        deleteButton.isVisible = false
        deleteButton.scaleWidth = 0f

        swapBranchesButton.isVisible = false
        swapBranchesButton.scaleWidth = 0f

        thenBranchAddRightButton.isVisible = false
        thenBranchAddRightButton.scaleWidth = 0f

        elseBranchAddRightButton.isVisible = false
        elseBranchAddRightButton.scaleWidth = 0f

        hideMargins()
    }

    override fun showErrorMessage() {
        errorMessage.isVisible = true
        errorMessage.scaleWidth = 1f
    }

    override fun hideErrorMessage() {
        errorMessage.isVisible = false
        errorMessage.scaleWidth = 0f
    }

    override fun copy(nodes: ObjectList<RuleTreeNode>): NodeGroup = ConditionNodeGroup(nodes)

    private fun showMargins() {
        addLeftButtonMarginStart.isVisible = true
        addLeftButtonMarginStart.scaleWidth = 1f

        thenBranchAddRightButtonMarginEnd.isVisible = true
        thenBranchAddRightButtonMarginEnd.scaleWidth = 1f

        elseBranchAddRightButtonMarginEnd.isVisible = true
        elseBranchAddRightButtonMarginEnd.scaleWidth = 1f
    }

    private fun hideMargins() {
        addLeftButtonMarginStart.isVisible = false
        addLeftButtonMarginStart.scaleWidth = 0f

        thenBranchAddRightButtonMarginEnd.isVisible = false
        thenBranchAddRightButtonMarginEnd.scaleWidth = 0f

        elseBranchAddRightButtonMarginEnd.isVisible = false
        elseBranchAddRightButtonMarginEnd.scaleWidth = 0f
    }



    class CreationResult(
        val then: List<RuleTreeNodeFactory>,
        val `else`: List<RuleTreeNodeFactory>,
    )

    companion object {

        fun create(
            id: Long,
            isValid: Boolean,

            @StringRes conditionResId: Int,
            conditionArgs: Any? = null,

            @StringRes errorResId: Int,
            errorArgs: Any? = null
        ): CreationResult {

            val addLeftButtonMarginStart = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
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
                    id = id,
                    index = index,
                    type = ConditionAddLeftIconButton(),
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    contentDescriptionResId = R.string.node_add_left,
                    drawableResId = R.drawable.plus,
                    hasBackgroundColor = true,
                    isLeftRounded = true
                )
            }



            val editButton = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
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
                    id = id,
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
                    id = id,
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
                    id = id,
                    index = index,
                    type = ConditionPrefix(),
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
                    id = id,
                    index = index,
                    type = ConditionThenBranchRoot(),
                    level = level.toFloat(),
                    isClickable = false,
                    textResId = R.string.then_branch,
                    contentDescriptionResId = R.string.then_branch,
                    hasBackgroundColor = false
                )
            }

            val thenBranchAddRightButton = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    index = index,
                    type = ConditionThenBranchRootAddRightIconButton(),
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    contentDescriptionResId = R.string.node_add_right,
                    drawableResId = R.drawable.plus,
                    hasBackgroundColor = true,
                    isRightRounded = true
                )
            }

            val thenBranchAddRightButtonMarginEnd = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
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
                    id = id,
                    index = index,
                    type = ConditionElseBranchRoot(),
                    level = level.toFloat(),
                    isClickable = false,
                    textResId = R.string.else_branch,
                    contentDescriptionResId = R.string.else_branch,
                    hasBackgroundColor = false
                )
            }

            val elseBranchAddRightButton = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    index = index,
                    type = ConditionElseBranchRootAddRightIconButton(),
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    contentDescriptionResId = R.string.node_add_right,
                    drawableResId = R.drawable.plus,
                    hasBackgroundColor = true,
                    isRightRounded = true
                )
            }

            val elseBranchAddRightButtonMarginEnd = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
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
                    id = id,
                    index = index,
                    type = ConditionBody(),
                    level = level.toFloat(),
                    textResId = conditionResId,
                    textArgs = conditionArgs,
                    isValid = isValid,
                    contentDescriptionResId = conditionResId,
                    contentDescriptionArgs = conditionArgs,
                    scaleInvalidHighlightWidth =  if (isValid) 0f else 1f,
                    scaleInvalidHighlightHeight =  if (isValid) 0f else 1f,

                    prefixNodeIndex = prefixIndex,
                    thenBranchRootNodeIndex = thenBranchRootIndex,
                    elseBranchRootNodeIndex = elseBranchRootIndex
                )
            }

            val showErrorMessageButton = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    index = index,
                    type = ShowErrorMessageButton(),
                    level = level.toFloat(),
                    isVisible = !isValid,
                    scaleWidth = if (isValid) 0f else 1f,
                    contentDescriptionResId = R.string.show_error_message,
                    drawableResId = R.drawable.alert
                )
            }

            val errorMessage = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    index = index,
                    type = ErrorMessage(),
                    level = level.toFloat(),
                    textResId = errorResId,
                    textArgs = errorArgs,
                    isClickable = false,
                    isVisible = false,
                    scaleWidth = 0f,
                )
            }

            return CreationResult(
                then = listOf(
                    addLeftButtonMarginStart, addLeftButton,
                    editButton, deleteButton, swapBranchesButton,
                    showErrorMessageButton, errorMessage,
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
