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

    val addLeftButtonMarginStart: RuleTreeNode
    val addLeftButton: RuleTreeNode

    val editButton: RuleTreeNode
    val deleteButton: RuleTreeNode

    val addRightButton: RuleTreeNode
    val addRightButtonMarginEnd: RuleTreeNode

    constructor(nodes: ObjectList<RuleTreeNode>) {
        this.nodes = nodes

        this.addLeftButtonMarginStart = nodes[0]
        this.addLeftButton = nodes[1]
        this.editButton = nodes[2]
        this.deleteButton = nodes[3]
        this.showErrorMessageButton = nodes[4]
        this.errorMessage = nodes[5]
        this.body = nodes[6]
        this.addRightButton = nodes[7]
        this.addRightButtonMarginEnd = nodes[8]
    }

    override fun expand() {
        addLeftButton.isVisible = true
        addLeftButton.scaleWidth = 1f

        editButton.isVisible = true
        editButton.scaleWidth = 1f

        deleteButton.isVisible = true
        deleteButton.scaleWidth = 1f

        addRightButton.isVisible = true
        addRightButton.scaleWidth = 1f

        showMargins()
    }

    override fun collapse() {
        addLeftButton.isVisible = false
        addLeftButton.scaleWidth = 0f

        editButton.isVisible = false
        editButton.scaleWidth = 0f

        deleteButton.isVisible = false
        deleteButton.scaleWidth = 0f

        addRightButton.isVisible = false
        addRightButton.scaleWidth = 0f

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

    override fun copy(nodes: ObjectList<RuleTreeNode>): NodeGroup = ActionNodeGroup(nodes)

    private fun showMargins() {
        addLeftButtonMarginStart.isVisible = true
        addLeftButtonMarginStart.scaleWidth = 1f

        addRightButtonMarginEnd.isVisible = true
        addRightButtonMarginEnd.scaleWidth = 1f
    }

    private fun hideMargins() {
        addLeftButtonMarginStart.isVisible = false
        addLeftButtonMarginStart.scaleWidth = 0f

        addRightButtonMarginEnd.isVisible = false
        addRightButtonMarginEnd.scaleWidth = 0f
    }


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
                    scaleInvalidHighlightWidth =  if (isValid) 0f else 1f,
                    scaleInvalidHighlightHeight =  if (isValid) 0f else 1f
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