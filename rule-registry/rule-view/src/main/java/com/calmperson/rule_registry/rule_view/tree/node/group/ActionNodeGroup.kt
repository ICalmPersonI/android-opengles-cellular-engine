package com.calmperson.rule_registry.rule_view.tree.node.group

import androidx.annotation.StringRes
import com.calmperson.cellular_engine.rule.api.RuleNodeType
import com.calmperson.resources.R
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType.*
import com.calmperson.rule_registry.rule_view.tree.parser.RuleTreeNodeFactory
import it.unimi.dsi.fastutil.objects.ObjectList
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
internal class ActionNodeGroup : NodeGroup {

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

    val addRightActionNodeButton: RuleTreeNode
    val addRightCondNodeButton: RuleTreeNode
    val addRightSetNodeButton: RuleTreeNode
    val marginEnd: RuleTreeNode

    constructor(version: Int, nodes: ObjectList<RuleTreeNode>) {
        this.version = version
        this.nodes = nodes

        this.marginStart = nodes[0]
        this.addLeftSetNodeButton = nodes[1]
        this.addLeftCondNodeButton = nodes[2]
        this.addLeftActionNodeButton = nodes[3]
        this.editButton = nodes[4]
        this.deleteButton = nodes[5]
        this.showErrorMessageButton = nodes[6]
        this.errorMessage = nodes[7]
        this.body = nodes[8]
        this.addRightActionNodeButton = nodes[9]
        this.addRightCondNodeButton = nodes[10]
        this.addRightSetNodeButton = nodes[11]
        this.marginEnd = nodes[12]
    }

    override fun expand() {
        marginStart.isVisible = true
        addLeftSetNodeButton.isVisible = true
        addLeftCondNodeButton.isVisible = true
        addLeftActionNodeButton.isVisible = true
        editButton.isVisible = true
        deleteButton.isVisible = true
        addRightActionNodeButton.isVisible = true
        addRightCondNodeButton.isVisible = true
        addRightSetNodeButton.isVisible = true
        marginEnd.isVisible = true

        marginStart.scaleWidth = 1f
        addLeftSetNodeButton.scaleWidth = 1f
        addLeftCondNodeButton.scaleWidth = 1f
        addLeftActionNodeButton.scaleWidth = 1f
        editButton.scaleWidth = 1f
        deleteButton.scaleWidth = 1f
        addRightActionNodeButton.scaleWidth = 1f
        addRightCondNodeButton.scaleWidth = 1f
        addRightSetNodeButton.scaleWidth = 1f
        marginEnd.scaleWidth = 1f
    }

    override fun collapse() {
        marginStart.isVisible = false
        addLeftSetNodeButton.isVisible = false
        addLeftCondNodeButton.isVisible = false
        addLeftActionNodeButton.isVisible = false
        editButton.isVisible = false
        deleteButton.isVisible = false
        addRightActionNodeButton.isVisible = false
        addRightCondNodeButton.isVisible = false
        addRightSetNodeButton.isVisible = false
        marginEnd.isVisible = false

        marginStart.scaleWidth = 0f
        addLeftSetNodeButton.scaleWidth = 0f
        addLeftCondNodeButton.scaleWidth = 0f
        addLeftActionNodeButton.scaleWidth = 0f
        editButton.scaleWidth = 0f
        deleteButton.scaleWidth = 0f
        addRightActionNodeButton.scaleWidth = 0f
        addRightCondNodeButton.scaleWidth = 0f
        addRightSetNodeButton.scaleWidth = 0f
        marginEnd.scaleWidth = 0f
    }

    override fun showErrorMessage() {
        errorMessage.isVisible = true
        errorMessage.scaleWidth = 1f
    }

    override fun hideErrorMessage() {
        errorMessage.isVisible = false
        errorMessage.scaleWidth = 0f
    }

    override fun copy(nodes: ObjectList<RuleTreeNode>): NodeGroup = ActionNodeGroup(version, nodes)

    companion object {

        class CreationResult(
            val nodes: List<RuleTreeNodeFactory>
        )

        fun create(
            id: Uuid,
            isValid: Boolean,

            @StringRes textResId: Int,
            textArgs: Any? = null,

            @StringRes errorResId: Int,
            errorArgs: Any? = null
        ): CreationResult {

            val marginStart = RuleTreeNodeFactory { level, index ->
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
                    type = ActionAddLeftNodeButton(RuleNodeType.Set),
                    index = index,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    textResId = R.string.add_node_set_left,
                    contentDescriptionResId = R.string.node_add_left_set_node,
                    isLeftRounded = true
                )
            }
            val addLeftCondNode = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    type = ActionAddLeftNodeButton(RuleNodeType.Condition),
                    index = index,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    textResId = R.string.add_node_condition_left,
                    contentDescriptionResId = R.string.node_add_left_cond_node
                )
            }
            val addLeftActionNode = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    type = ActionAddLeftNodeButton(RuleNodeType.Action),
                    index = index,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    textResId = R.string.add_node_action_left,
                    contentDescriptionResId = R.string.node_add_left_action_node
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
                    contentDescriptionResId = R.string.node_replace,
                    drawableResId = R.drawable.pencil,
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
                    contentDescriptionResId = R.string.node_delete,
                    drawableResId = R.drawable.trash,
                )
            }


            val body = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    index = index,
                    type = ActionBody,
                    level = level.toFloat(),
                    textResId = textResId,
                    textArgs = textArgs,
                    isValid = isValid,
                    contentDescriptionResId = textResId,
                    contentDescriptionArgs = textArgs,
                    invalidHighlightProgress = if (isValid) 0f else 1f
                )
            }

            val addRightActionNode = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    type = ActionAddRightNodeButton(RuleNodeType.Action),
                    index = index,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    textResId = R.string.add_node_action_right,
                    contentDescriptionResId = R.string.node_add_right_action_node
                )
            }

            val addRightCondNode = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    type = ActionAddRightNodeButton(RuleNodeType.Condition),
                    index = index,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    textResId = R.string.add_node_condition_right,
                    contentDescriptionResId = R.string.node_add_right_cond_node
                )
            }

            val addRightSetNode = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    type = ActionAddRightNodeButton(RuleNodeType.Set),
                    index = index,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    textResId = R.string.add_node_set_right,
                    contentDescriptionResId = R.string.node_add_right_set_node,
                    isRightRounded = true
                )
            }

            val marginEnd = RuleTreeNodeFactory { level, index ->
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

            val showErrorMessageButton = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    index = index,
                    type = ShowErrorMessageButton,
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
                    type = ErrorMessage,
                    level = level.toFloat(),
                    textResId = errorResId,
                    textArgs = errorArgs,
                    isClickable = false,
                    isVisible = false,
                    scaleWidth = 0f,
                )
            }

            return CreationResult(
                nodes = listOf(
                    marginStart,
                    addLeftSetNode, addLeftCondNode, addLeftActionNode,
                    editButton, deleteButton,
                    showErrorMessageButton, errorMessage,
                    body,
                    addRightActionNode, addRightCondNode, addRightSetNode,
                    marginEnd
                )
            )
        }
    }

}