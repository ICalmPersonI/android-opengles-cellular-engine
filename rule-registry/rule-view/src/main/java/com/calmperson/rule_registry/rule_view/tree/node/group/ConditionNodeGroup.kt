package com.calmperson.rule_registry.rule_view.tree.node.group

import com.calmperson.cellular_engine.rule.api.node.RuleNodeType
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
    val addLeftSetNodeButton: RuleTreeNode
    val addLeftCondNodeButton: RuleTreeNode
    val addLeftActionNodeButton: RuleTreeNode

    val editButton: RuleTreeNode
    val deleteButton: RuleTreeNode
    val swapBranchesButton: RuleTreeNode

    val prefix: RuleTreeNode

    val thenBranchRoot: RuleTreeNode
    val thenBranchAddRightActionNodeButton: RuleTreeNode
    val thenBranchAddRightCondNodeButton: RuleTreeNode
    val thenBranchAddRightSetNodeButton: RuleTreeNode
    val thenBranchMarginEnd: RuleTreeNode

    val elseBranchRoot: RuleTreeNode
    val elseBranchAddRightActionNodeButton: RuleTreeNode
    val elseBranchAddRightCondNodeButton: RuleTreeNode
    val elseBranchAddRightSetNodeButton: RuleTreeNode
    val elseBranchMarginEnd: RuleTreeNode

    constructor(version: Int, nodes: ObjectList<RuleTreeNode>) {
        this.version = version
        this.nodes = nodes

        this.marginStart = nodes[0]
        this.addLeftSetNodeButton = nodes[1]
        this.addLeftCondNodeButton = nodes[2]
        this.addLeftActionNodeButton = nodes[3]
        this.editButton = nodes[4]
        this.deleteButton = nodes[5]
        this.swapBranchesButton = nodes[6]
        this.showErrorMessageButton = nodes[7]
        this.errorMessage = nodes[8]
        this.prefix = nodes[9]
        this.body = nodes[10]
        this.thenBranchRoot = nodes[11]
        this.thenBranchAddRightActionNodeButton = nodes[12]
        this.thenBranchAddRightCondNodeButton = nodes[13]
        this.thenBranchAddRightSetNodeButton = nodes[14]
        this.thenBranchMarginEnd = nodes[15]
        this.elseBranchRoot = nodes[16]
        this.elseBranchAddRightActionNodeButton = nodes[17]
        this.elseBranchAddRightCondNodeButton = nodes[18]
        this.elseBranchAddRightSetNodeButton = nodes[19]
        this.elseBranchMarginEnd = nodes[20]
    }

    override fun expand() {
        addLeftSetNodeButton.isVisible = true
        addLeftCondNodeButton.isVisible = true
        addLeftActionNodeButton.isVisible = true
        editButton.isVisible = true
        deleteButton.isVisible = true
        swapBranchesButton.isVisible = true
        thenBranchAddRightActionNodeButton.isVisible = true
        thenBranchAddRightCondNodeButton.isVisible = true
        thenBranchAddRightSetNodeButton.isVisible = true
        elseBranchAddRightActionNodeButton.isVisible = true
        elseBranchAddRightCondNodeButton.isVisible = true
        elseBranchAddRightSetNodeButton.isVisible = true
        marginStart.isVisible = true
        thenBranchMarginEnd.isVisible = true
        elseBranchMarginEnd.isVisible = true

        addLeftSetNodeButton.scaleWidth = 1f
        addLeftCondNodeButton.scaleWidth = 1f
        addLeftActionNodeButton.scaleWidth = 1f
        editButton.scaleWidth = 1f
        deleteButton.scaleWidth = 1f
        swapBranchesButton.scaleWidth = 1f
        thenBranchAddRightActionNodeButton.scaleWidth = 1f
        thenBranchAddRightCondNodeButton.scaleWidth = 1f
        thenBranchAddRightSetNodeButton.scaleWidth = 1f
        elseBranchAddRightActionNodeButton.scaleWidth = 1f
        elseBranchAddRightCondNodeButton.scaleWidth = 1f
        elseBranchAddRightSetNodeButton.scaleWidth = 1f
        marginStart.scaleWidth = 1f
        thenBranchMarginEnd.scaleWidth = 1f
        elseBranchMarginEnd.scaleWidth = 1f
    }

    override fun collapse() {
        addLeftSetNodeButton.isVisible = false
        addLeftCondNodeButton.isVisible = false
        addLeftActionNodeButton.isVisible = false
        editButton.isVisible = false
        deleteButton.isVisible = false
        swapBranchesButton.isVisible = false
        thenBranchAddRightActionNodeButton.isVisible = false
        thenBranchAddRightCondNodeButton.isVisible = false
        thenBranchAddRightSetNodeButton.isVisible = false
        elseBranchAddRightActionNodeButton.isVisible = false
        elseBranchAddRightCondNodeButton.isVisible = false
        elseBranchAddRightSetNodeButton.isVisible = false
        marginStart.isVisible = false
        thenBranchMarginEnd.isVisible = false
        elseBranchMarginEnd.isVisible = false

        addLeftSetNodeButton.scaleWidth = 0f
        addLeftCondNodeButton.scaleWidth = 0f
        addLeftActionNodeButton.scaleWidth = 0f
        editButton.scaleWidth = 0f
        deleteButton.scaleWidth = 0f
        swapBranchesButton.scaleWidth = 0f
        thenBranchAddRightActionNodeButton.scaleWidth = 0f
        thenBranchAddRightCondNodeButton.scaleWidth = 0f
        thenBranchAddRightSetNodeButton.scaleWidth = 0f
        elseBranchAddRightActionNodeButton.scaleWidth = 0f
        elseBranchAddRightCondNodeButton.scaleWidth = 0f
        elseBranchAddRightSetNodeButton.scaleWidth = 0f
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

            val addLeftSetNode = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    type = ConditionAddLeftNodeButton(RuleNodeType.Set),
                    index = index,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    text = Text.StringResource(R.string.add_node_set_left),
                    contentDescription = Text.StringResource(R.string.node_add_left_set_node),
                    isLeftRounded = true
                )
            }
            val addLeftCondNode = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    type = ConditionAddLeftNodeButton(RuleNodeType.Condition),
                    index = index,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    text = Text.StringResource(R.string.add_node_condition_left),
                    contentDescription = Text.StringResource(R.string.node_add_left_cond_node)
                )
            }
            val addLeftActionNode = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    type = ConditionAddLeftNodeButton(RuleNodeType.Action),
                    index = index,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    text = Text.StringResource(R.string.add_node_action_left),
                    contentDescription = Text.StringResource(R.string.node_add_left_action_node)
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


            val thenBranchAddRightActionNode = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    type = ConditionThenBranchRootAddRightNodeButton(RuleNodeType.Action),
                    index = index,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    text = Text.StringResource(R.string.add_node_action_right),
                    contentDescription = Text.StringResource(R.string.node_add_right_action_node),
                )
            }

            val thenBranchAddRightCondNode = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    type = ConditionThenBranchRootAddRightNodeButton(RuleNodeType.Condition),
                    index = index,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    text = Text.StringResource(R.string.add_node_condition_right),
                    contentDescription = Text.StringResource(R.string.node_add_right_cond_node)
                )
            }

            val thenBranchAddRightSetNode = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    type = ConditionThenBranchRootAddRightNodeButton(RuleNodeType.Set),
                    index = index,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    text = Text.StringResource(R.string.add_node_set_right),
                    contentDescription = Text.StringResource(R.string.node_add_right_set_node),
                    isRightRounded = true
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

            val elseBranchAddRightActionNode = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    type = ConditionElseBranchRootAddRightNodeButton(RuleNodeType.Action),
                    index = index,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    text = Text.StringResource(R.string.add_node_action_right),
                    contentDescription = Text.StringResource(R.string.node_add_right_action_node)
                )
            }

            val elseBranchAddRightCondNode = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    type = ConditionElseBranchRootAddRightNodeButton(RuleNodeType.Condition),
                    index = index,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    text = Text.StringResource(R.string.add_node_condition_right),
                    contentDescription = Text.StringResource(R.string.node_add_right_cond_node)
                )
            }

            val elseBranchAddRightSetNode = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    type = ConditionElseBranchRootAddRightNodeButton(RuleNodeType.Set),
                    index = index,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    text = Text.StringResource(R.string.add_node_set_right),
                    contentDescription = Text.StringResource(R.string.node_add_right_set_node),
                    isRightRounded = true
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
                    isClickable = false,
                    isVisible = false,
                    scaleWidth = 0f,
                )
            }

            return CreationResult(
                then = listOf(
                    addLeftButtonMarginStart, addLeftSetNode, addLeftCondNode, addLeftActionNode,
                    editButton, deleteButton, swapBranchesButton,
                    showErrorMessageButton, errorMessage,
                    prefix, conditionNodeBody,
                    thenBranchRoot, thenBranchAddRightActionNode, thenBranchAddRightCondNode, thenBranchAddRightSetNode, thenBranchAddRightButtonMarginEnd
                ),
                `else` = listOf(
                    elseBranchRoot, elseBranchAddRightActionNode, elseBranchAddRightCondNode, elseBranchAddRightSetNode, elseBranchAddRightButtonMarginEnd
                )
            )
        }
    }

}
