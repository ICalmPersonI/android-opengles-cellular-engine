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
internal class SetNodeGroup : NodeGroup {

    override val version: Int

    override val nodes: ObjectList<RuleTreeNode>
    override val body: RuleTreeNode
    override val errorMessage: RuleTreeNode
    override val showErrorMessageButton: RuleTreeNode

    val marginStart: RuleTreeNode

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
        this.editButton = nodes[1]
        this.deleteButton = nodes[2]
        this.showErrorMessageButton = nodes[3]
        this.errorMessage = nodes[4]
        this.body = nodes[5]
        this.addRightActionNodeButton = nodes[6]
        this.addRightCondNodeButton = nodes[7]
        this.addRightSetNodeButton = nodes[8]
        this.marginEnd = nodes[9]
    }

    override fun expand() {
        editButton.isVisible = true
        deleteButton.isVisible = true
        addRightActionNodeButton.isVisible = true
        addRightCondNodeButton.isVisible = true
        addRightSetNodeButton.isVisible = true
        marginStart.isVisible = true
        marginEnd.isVisible = true

        editButton.scaleWidth = 1f
        deleteButton.scaleWidth = 1f
        addRightActionNodeButton.scaleWidth = 1f
        addRightCondNodeButton.scaleWidth = 1f
        addRightSetNodeButton.scaleWidth = 1f
        marginStart.scaleWidth = 1f
        marginEnd.scaleWidth = 1f
    }

    override fun collapse() {
        editButton.isVisible = false
        deleteButton.isVisible = false
        addRightActionNodeButton.isVisible = false
        addRightCondNodeButton.isVisible = false
        addRightSetNodeButton.isVisible = false
        marginStart.isVisible = false
        marginEnd.isVisible = false

        editButton.scaleWidth = 0f
        deleteButton.scaleWidth = 0f
        addRightActionNodeButton.scaleWidth = 0f
        addRightCondNodeButton.scaleWidth = 0f
        addRightSetNodeButton.scaleWidth = 0f
        marginStart.scaleWidth = 0f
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

    override fun copy(nodes: ObjectList<RuleTreeNode>): NodeGroup = SetNodeGroup(version, nodes)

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
                    isLeftRounded = true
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
                    type = SetBody,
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
                    type = SetAddRightNodeButton(RuleNodeType.Action),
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
                    type = SetAddRightNodeButton(RuleNodeType.Condition),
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
                    type = SetAddRightNodeButton(RuleNodeType.Set),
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