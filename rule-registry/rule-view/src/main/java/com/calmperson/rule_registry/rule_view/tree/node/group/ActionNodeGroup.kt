package com.calmperson.rule_registry.rule_view.tree.node.group

import com.calmperson.resources.R
import com.calmperson.resources.Text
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
    val addLeftNodeButton: RuleTreeNode

    val editButton: RuleTreeNode
    val deleteButton: RuleTreeNode

    val addRightNodeButton: RuleTreeNode
    val marginEnd: RuleTreeNode

    constructor(version: Int, nodes: ObjectList<RuleTreeNode>) {
        this.version = version
        this.nodes = nodes

        this.marginStart = nodes[0]
        this.addLeftNodeButton = nodes[1]
        this.editButton = nodes[2]
        this.deleteButton = nodes[3]
        this.showErrorMessageButton = nodes[4]
        this.errorMessage = nodes[5]
        this.body = nodes[6]
        this.addRightNodeButton = nodes[7]
        this.marginEnd = nodes[8]
    }

    override fun expand() {
        marginStart.isVisible = true
        addLeftNodeButton.isVisible = true
        editButton.isVisible = true
        deleteButton.isVisible = true
        addRightNodeButton.isVisible = true
        marginEnd.isVisible = true

        marginStart.scaleWidth = 1f
        addLeftNodeButton.scaleWidth = 1f
        editButton.scaleWidth = 1f
        deleteButton.scaleWidth = 1f
        addRightNodeButton.scaleWidth = 1f
        marginEnd.scaleWidth = 1f
    }

    override fun collapse() {
        marginStart.isVisible = false
        addLeftNodeButton.isVisible = false
        editButton.isVisible = false
        deleteButton.isVisible = false
        addRightNodeButton.isVisible = false
        marginEnd.isVisible = false

        marginStart.scaleWidth = 0f
        addLeftNodeButton.scaleWidth = 0f
        editButton.scaleWidth = 0f
        deleteButton.scaleWidth = 0f
        addRightNodeButton.scaleWidth = 0f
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

            text: Text,
            error: Text,

            isErrorMessageClickable: Boolean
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

            val addLeftNodeButton = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    type = ActionAddLeftNodeButton,
                    index = index,
                    level = level.toFloat(),
                    isVisible = false,
                    isLeftRounded = true,
                    scaleWidth = 0f,
                    drawableResId = R.drawable.plus,
                    contentDescription = Text.StringResource(R.string.content_description_node_add_node_left),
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
                )
            }


            val body = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    index = index,
                    type = ActionBody,
                    level = level.toFloat(),
                    text = text,
                    contentDescription = text,
                    isValid = isValid,
                    invalidHighlightProgress = if (isValid) 0f else 1f
                )
            }

            val addRightNodeButton = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    type = ActionAddRightNodeButton,
                    index = index,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    isRightRounded = true,
                    drawableResId = R.drawable.plus,
                    contentDescription = Text.StringResource(R.string.content_description_node_add_node_right)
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
                nodes = listOf(
                    marginStart,
                    addLeftNodeButton, editButton, deleteButton,
                    showErrorMessageButton, errorMessage,
                    body,
                    addRightNodeButton, marginEnd
                )
            )
        }
    }

}