package com.calmperson.rule_registry.rule_view.tree.node.group

import androidx.annotation.StringRes
import com.calmperson.resources.R
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType.*
import com.calmperson.rule_registry.rule_view.tree.parser.RuleTreeNodeFactory
import it.unimi.dsi.fastutil.objects.ObjectList


internal class RootNodeGroup : NodeGroup {

    override val nodes: ObjectList<RuleTreeNode>
    override val body: RuleTreeNode
    override val errorMessage: RuleTreeNode? = null
    override val showErrorMessageButton: RuleTreeNode? = null

    val addRightButton: RuleTreeNode
    val addRightButtonMarginEnd: RuleTreeNode

    constructor(nodes: ObjectList<RuleTreeNode>) {
        this.nodes = nodes

        this.body = nodes[0]
        this.addRightButton = nodes[1]
        this.addRightButtonMarginEnd = nodes[2]
    }

    override fun expand() {
        addRightButton.isVisible = true
        addRightButton.scaleWidth = 1f

        addRightButtonMarginEnd.isVisible = true
        addRightButtonMarginEnd.scaleWidth = 1f
    }

    override fun collapse() {
        addRightButton.isVisible = false
        addRightButton.scaleWidth = 0f

        addRightButtonMarginEnd.isVisible = false
        addRightButtonMarginEnd.scaleWidth = 0f
    }

    override fun showErrorMessage() { }
    override fun hideErrorMessage() { }

    override fun copy(nodes: ObjectList<RuleTreeNode>): NodeGroup = RootNodeGroup(nodes)

    companion object {

        class CreationResult(
            val nodes: List<RuleTreeNodeFactory>
        )

        fun create(
            id: Long,
            
            @StringRes textResId: Int,
            textArgs: Any? = null
        ): CreationResult {
            val body = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    index = index,
                    type = RootBody(),
                    level = level.toFloat(),
                    isClickable = true,
                    textResId = textResId,
                    textArgs = textArgs,
                    isValid = true,
                    contentDescriptionResId = textResId,
                    contentDescriptionArgs = textArgs,
                    hasBackgroundColor = true
                )
            }

            val addRightButton = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    index = index,
                    type = RootAddRightIconButton(),
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    contentDescriptionResId = R.string.node_add_right,
                    drawableResId = R.drawable.plus,
                    hasBackgroundColor = true,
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

            return CreationResult(
                nodes = listOf(body, addRightButton, addRightButtonMarginEnd)
            )
        }
    }

}

