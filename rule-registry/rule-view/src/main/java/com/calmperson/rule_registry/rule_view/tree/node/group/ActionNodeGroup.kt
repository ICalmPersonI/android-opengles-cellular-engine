package com.calmperson.rule_registry.rule_view.tree.node.group

import androidx.annotation.StringRes
import com.calmperson.resources.R
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType.*
import com.calmperson.rule_registry.rule_view.tree.parser.RuleTreeNodeFactory
import it.unimi.dsi.fastutil.objects.ObjectList

internal class ActionNodeGroup : NodeGroup {

    override val nodes: ObjectList<RuleTreeNode>
    override val body: RuleTreeNode
    override val errorMessage: RuleTreeNode
    override val showErrorMessageButton: RuleTreeNode

    val marginStart: RuleTreeNode
    val addLeftButton: RuleTreeNode

    val editButton: RuleTreeNode
    val deleteButton: RuleTreeNode

    val addRightButton: RuleTreeNode
    val marginEnd: RuleTreeNode

    constructor(nodes: ObjectList<RuleTreeNode>) {
        this.nodes = nodes

        this.marginStart = nodes[0]
        this.addLeftButton = nodes[1]
        this.editButton = nodes[2]
        this.deleteButton = nodes[3]
        this.showErrorMessageButton = nodes[4]
        this.errorMessage = nodes[5]
        this.body = nodes[6]
        this.addRightButton = nodes[7]
        this.marginEnd = nodes[8]
    }

    override fun expand() {
        addLeftButton.isVisible = true
        editButton.isVisible = true
        deleteButton.isVisible = true
        addRightButton.isVisible = true
        marginStart.isVisible = true
        marginEnd.isVisible = true

        addLeftButton.scaleWidth = 1f
        editButton.scaleWidth = 1f
        deleteButton.scaleWidth = 1f
        addRightButton.scaleWidth = 1f
        marginStart.scaleWidth = 1f
        marginEnd.scaleWidth = 1f
    }

    override fun collapse() {
        addLeftButton.isVisible = false
        editButton.isVisible = false
        deleteButton.isVisible = false
        addRightButton.isVisible = false
        marginStart.isVisible = false
        marginEnd.isVisible = false

        addLeftButton.scaleWidth = 0f
        editButton.scaleWidth = 0f
        deleteButton.scaleWidth = 0f
        addRightButton.scaleWidth = 0f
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

    override fun copy(nodes: ObjectList<RuleTreeNode>): NodeGroup = ActionNodeGroup(nodes)

    companion object {

        class CreationResult(
            val nodes: List<RuleTreeNodeFactory>
        )

        fun create(
            id: Long,
            isValid: Boolean,

            @StringRes textResId: Int,
            textArgs: Any? = null,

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
                    hasBackgroundColor = false
                )
            }

            val addLeftButton = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    type = ActionAddLeftIconButton(),
                    index = index,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    contentDescriptionResId = R.string.node_add_left,
                    drawableResId = R.drawable.plus,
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
                )
            }


            val body = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    index = index,
                    type = ActionBody(),
                    level = level.toFloat(),
                    textResId = textResId,
                    textArgs = textArgs,
                    isValid = isValid,
                    contentDescriptionResId = textResId,
                    contentDescriptionArgs = textArgs,
                    invalidHighlightProgress = if (isValid) 0f else 1f,
                    //scaleInvalidHighlightHeight = if (isValid) 0f else 1f
                )
            }

            val addRightButton = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    index = index,
                    type = ActionAddRightIconButton(),
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    contentDescriptionResId = R.string.node_add_right,
                    drawableResId = R.drawable.plus,
                    isRightRounded = true
                )
            }

            val addRightButtonMarginEnd = RuleTreeNodeFactory { level, index ->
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
                nodes = listOf(
                    addLeftButtonMarginStart, addLeftButton,
                    editButton, deleteButton,
                    showErrorMessageButton, errorMessage,
                    body,
                    addRightButton, addRightButtonMarginEnd
                )
            )
        }
    }

}