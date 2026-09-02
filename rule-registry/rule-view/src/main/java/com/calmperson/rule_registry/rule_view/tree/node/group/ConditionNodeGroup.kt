package com.calmperson.rule_registry.rule_view.tree.node.group

import com.calmperson.resources.R
import com.calmperson.resources.Text
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeConditionNode
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType.*
import com.calmperson.rule_registry.rule_view.tree.parser.RuleTreeNodeFactory
import it.unimi.dsi.fastutil.objects.ObjectList
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
internal class ConditionNodeGroup : NodeGroup {
    override val version: Int
    override val nodes: ObjectList<RuleTreeNode>
    override val body: RuleTreeNode
    override val errorMessage: RuleTreeNode
    override val showErrorMessageButton: RuleTreeNode

    val marginStart: RuleTreeNode
    val addLeftNodeButton: RuleTreeNode

    val editButton: RuleTreeNode
    val deleteButton: RuleTreeNode
    val swapBranchesButton: RuleTreeNode

    val prefix: RuleTreeNode

    val thenBranchRoot: RuleTreeNode
    val thenBranchAddRightNodeButton: RuleTreeNode
    val thenBranchMarginEnd: RuleTreeNode

    val elseBranchRoot: RuleTreeNode
    val elseBranchAddRightNodeButton: RuleTreeNode
    val elseBranchMarginEnd: RuleTreeNode

    constructor(version: Int, nodes: ObjectList<RuleTreeNode>) {
        this.version = version
        this.nodes = nodes

        this.marginStart = nodes[0]
        this.addLeftNodeButton = nodes[1]
        this.editButton = nodes[2]
        this.deleteButton = nodes[3]
        this.swapBranchesButton = nodes[4]
        this.showErrorMessageButton = nodes[5]
        this.errorMessage = nodes[6]
        this.prefix = nodes[7]
        this.body = nodes[8]
        this.thenBranchRoot = nodes[9]
        this.thenBranchAddRightNodeButton = nodes[10]
        this.thenBranchMarginEnd = nodes[11]
        this.elseBranchRoot = nodes[12]
        this.elseBranchAddRightNodeButton = nodes[13]
        this.elseBranchMarginEnd = nodes[14]
    }

    override fun expand() {
        addLeftNodeButton.isVisible = true
        editButton.isVisible = true
        deleteButton.isVisible = true
        swapBranchesButton.isVisible = true
        thenBranchAddRightNodeButton.isVisible = true
        elseBranchAddRightNodeButton.isVisible = true
        marginStart.isVisible = true
        thenBranchMarginEnd.isVisible = true
        elseBranchMarginEnd.isVisible = true

        addLeftNodeButton.scaleWidth = 1f
        editButton.scaleWidth = 1f
        deleteButton.scaleWidth = 1f
        swapBranchesButton.scaleWidth = 1f
        thenBranchAddRightNodeButton.scaleWidth = 1f
        elseBranchAddRightNodeButton.scaleWidth = 1f
        marginStart.scaleWidth = 1f
        thenBranchMarginEnd.scaleWidth = 1f
        elseBranchMarginEnd.scaleWidth = 1f
    }

    override fun collapse() {
        addLeftNodeButton.isVisible = false
        editButton.isVisible = false
        deleteButton.isVisible = false
        swapBranchesButton.isVisible = false
        thenBranchAddRightNodeButton.isVisible = false
        elseBranchAddRightNodeButton.isVisible = false
        marginStart.isVisible = false
        thenBranchMarginEnd.isVisible = false
        elseBranchMarginEnd.isVisible = false

        addLeftNodeButton.scaleWidth = 0f
        editButton.scaleWidth = 0f
        deleteButton.scaleWidth = 0f
        swapBranchesButton.scaleWidth = 0f
        thenBranchAddRightNodeButton.scaleWidth = 0f
        elseBranchAddRightNodeButton.scaleWidth = 0f
        marginStart.scaleWidth = 0f
        thenBranchMarginEnd.scaleWidth = 0f
        elseBranchMarginEnd.scaleWidth = 0f
    }

    override fun showErrorMessage() {
        errorMessage.isVisible = true
        errorMessage.scaleWidth = 1f
    }

    override fun hideErrorMessage() {
        errorMessage.isVisible = false
        errorMessage.scaleWidth = 0f
    }

    override fun copy(nodes: ObjectList<RuleTreeNode>): NodeGroup = ConditionNodeGroup(version, nodes)

    class CreationResult(
        val then: List<RuleTreeNodeFactory>,
        val `else`: List<RuleTreeNodeFactory>,
    )

    companion object {

        fun create(
            id: Uuid,
            isValid: Boolean,

            condition: Text,

            error: Text,
            isErrorMessageClickable: Boolean,
        ): CreationResult {

            val addLeftButtonMarginStart = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    index = index,
                    type = Space,
                    level = level.toFloat(),
                    isClickable = false,
                    isVisible = false,
                    scaleWidth = 0f,
                    hasBackgroundColor = false
                )
            }

            val addLeftNodeButton = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    type = ConditionAddLeftNodeButton,
                    index = index,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    isLeftRounded = true,
                    drawableResId = R.drawable.plus,
                    contentDescription = Text.StringResource(R.string.content_description_node_add_node_left)
                )
            }


            val editButton = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    index = index,
                    type = EditButton,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    contentDescription = Text.StringResource(R.string.node_replace),
                    drawableResId = R.drawable.pencil,
                    hasBackgroundColor = true
                )
            }

            val deleteButton = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    index = index,
                    type = DeleteButton,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    contentDescription = Text.StringResource(R.string.node_delete),
                    drawableResId = R.drawable.trash,
                    hasBackgroundColor = true
                )
            }

            val swapBranchesButton = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    index = index,
                    type = SwapBranchesButton,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    contentDescription = Text.StringResource(R.string.node_swap_branches),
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
                    type = ConditionPrefix,
                    level = level.toFloat(),
                    isClickable = false,
                    text = Text.StringResource(R.string.begin_condition_node),
                    contentDescription = Text.StringResource(R.string.begin_condition_node),
                    hasBackgroundColor = false
                )
            }


            val thenBranchRootIndex = LazyRef<Int>()
            val thenBranchRoot = RuleTreeNodeFactory { level, index ->
                thenBranchRootIndex.set(index)

                RuleTreeNode(
                    id = id,
                    index = index,
                    type = ConditionThenBranchRoot,
                    level = level.toFloat(),
                    isClickable = false,
                    text = Text.StringResource(R.string.then_branch),
                    contentDescription = Text.StringResource(R.string.then_branch),
                    hasBackgroundColor = false
                )
            }


            val thenBranchAddRightNodeButton = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    type = ConditionThenBranchRootAddRightNodeButton,
                    index = index,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    isRightRounded = true,
                    drawableResId = R.drawable.plus,
                    contentDescription = Text.StringResource(R.string.content_description_node_then_branch_add_node_right),
                )
            }

            val thenBranchAddRightButtonMarginEnd = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    index = index,
                    type = Space,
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
                    type = ConditionElseBranchRoot,
                    level = level.toFloat(),
                    isClickable = false,
                    text = Text.StringResource(R.string.else_branch),
                    contentDescription = Text.StringResource(R.string.else_branch),
                    hasBackgroundColor = false
                )
            }

            val elseBranchAddRightNodeButton = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    type = ConditionElseBranchRootAddRightNodeButton,
                    index = index,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    isRightRounded = true,
                    drawableResId = R.drawable.plus,
                    contentDescription = Text.StringResource(R.string.content_description_node_else_branch_add_node_right)
                )
            }

            val elseBranchAddRightButtonMarginEnd = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    index = index,
                    type = Space,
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
                    type = ConditionBody,
                    level = level.toFloat(),
                    text = condition,
                    isValid = isValid,
                    contentDescription = condition,
                    invalidHighlightProgress = if (isValid) 0f else 1f,

                    prefixNodeIndex = prefixIndex,
                    thenBranchRootNodeIndex = thenBranchRootIndex,
                    elseBranchRootNodeIndex = elseBranchRootIndex
                )
            }

            val showErrorMessageButton = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    index = index,
                    type = ShowErrorMessageButton,
                    level = level.toFloat(),
                    isVisible = !isValid,
                    scaleWidth = if (isValid) 0f else 1f,
                    contentDescription = Text.StringResource(R.string.show_error_message),
                    drawableResId = R.drawable.alert
                )
            }

            val errorMessage = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    index = index,
                    type = ErrorMessage,
                    level = level.toFloat(),
                    text = error,
                    isClickable = isErrorMessageClickable,
                    isVisible = false,
                    scaleWidth = 0f,
                )
            }

            return CreationResult(
                then = listOf(
                    addLeftButtonMarginStart, addLeftNodeButton,
                    editButton, deleteButton, swapBranchesButton,
                    showErrorMessageButton, errorMessage,
                    prefix, conditionNodeBody,
                    thenBranchRoot, thenBranchAddRightNodeButton, thenBranchAddRightButtonMarginEnd
                ),
                `else` = listOf(
                    elseBranchRoot, elseBranchAddRightNodeButton, elseBranchAddRightButtonMarginEnd
                )
            )
        }
    }

}
