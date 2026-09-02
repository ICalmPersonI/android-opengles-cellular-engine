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
internal class RootNodeGroup : NodeGroup {
    override val version: Int = 0
    override val nodes: ObjectList<RuleTreeNode>
    override val body: RuleTreeNode
    override val errorMessage: RuleTreeNode? = null
    override val showErrorMessageButton: RuleTreeNode? = null

    val addRightNodeButton: RuleTreeNode
    val marginEnd: RuleTreeNode

    constructor(nodes: ObjectList<RuleTreeNode>) {
        this.nodes = nodes

        this.body = nodes[0]
        this.addRightNodeButton = nodes[1]
        this.marginEnd = nodes[2]
    }

    override fun expand() {
        addRightNodeButton.isVisible = true
        marginEnd.isVisible = true

        addRightNodeButton.scaleWidth = 1f
        marginEnd.scaleWidth = 1f
    }

    override fun collapse() {
        addRightNodeButton.isVisible = true
        marginEnd.isVisible = false

        addRightNodeButton.scaleWidth = 0f
        marginEnd.scaleWidth = 0f
    }

    override fun showErrorMessage() { }
    override fun hideErrorMessage() { }

    override fun copy(nodes: ObjectList<RuleTreeNode>): NodeGroup = RootNodeGroup(nodes)

    companion object {

        class CreationResult(
            val nodes: List<RuleTreeNodeFactory>
        )

        fun create(
            id: Uuid,
            
            text: Text
        ): CreationResult {
            val body = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    index = index,
                    type = RootBody,
                    level = level.toFloat(),
                    isClickable = true,
                    text = text,
                    contentDescription = text,
                    isValid = true,
                    hasBackgroundColor = true
                )
            }

            val addRightNodeButton = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    type = RootAddRightNodeButton,
                    index = index,
                    level = level.toFloat(),
                    isVisible = false,
                    isRightRounded = true,
                    scaleWidth = 0f,
                    drawableResId = R.drawable.plus,
                    contentDescription = Text.StringResource(R.string.content_description_node_add_node_right)
                )
            }


            val addRightButtonMarginEnd = RuleTreeNodeFactory { level, index ->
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

            return CreationResult(
                nodes = listOf(
                    body, addRightNodeButton, addRightButtonMarginEnd
                )
            )
        }
    }

}

