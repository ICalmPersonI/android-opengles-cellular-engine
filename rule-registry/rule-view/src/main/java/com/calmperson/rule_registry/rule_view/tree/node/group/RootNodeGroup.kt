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
internal class RootNodeGroup : NodeGroup {
    override val version: Int = 0
    override val nodes: ObjectList<RuleTreeNode>
    override val body: RuleTreeNode
    override val errorMessage: RuleTreeNode? = null
    override val showErrorMessageButton: RuleTreeNode? = null

    val addRightActionNodeButton: RuleTreeNode
    val addRightCondNodeButton: RuleTreeNode
    val addRightSetNodeButton: RuleTreeNode
    val marginEnd: RuleTreeNode

    constructor(nodes: ObjectList<RuleTreeNode>) {
        this.nodes = nodes

        this.body = nodes[0]
        this.addRightActionNodeButton = nodes[1]
        this.addRightCondNodeButton = nodes[2]
        this.addRightSetNodeButton = nodes[3]
        this.marginEnd = nodes[4]
    }

    override fun expand() {
        addRightActionNodeButton.isVisible = true
        addRightCondNodeButton.isVisible = true
        addRightSetNodeButton.isVisible = true
        marginEnd.isVisible = true

        addRightActionNodeButton.scaleWidth = 1f
        addRightCondNodeButton.scaleWidth = 1f
        addRightSetNodeButton.scaleWidth = 1f
        marginEnd.scaleWidth = 1f
    }

    override fun collapse() {
        addRightActionNodeButton.isVisible = true
        addRightCondNodeButton.isVisible = true
        addRightSetNodeButton.isVisible = true
        marginEnd.isVisible = false

        addRightActionNodeButton.scaleWidth = 0f
        addRightCondNodeButton.scaleWidth = 0f
        addRightSetNodeButton.scaleWidth = 0f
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
            
            @StringRes textResId: Int,
            textArgs: Any? = null
        ): CreationResult {
            val body = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    index = index,
                    type = RootBody,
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

            val addRightActionNode = RuleTreeNodeFactory { level, index ->
                RuleTreeNode(
                    id = id,
                    type = RootAddRightNodeButton(RuleNodeType.Action),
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
                    type = RootAddRightNodeButton(RuleNodeType.Condition),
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
                    type = RootAddRightNodeButton(RuleNodeType.Set),
                    index = index,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    textResId = R.string.add_node_set_right,
                    contentDescriptionResId = R.string.node_add_right_set_node,
                    isRightRounded = true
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
                    body,
                    addRightActionNode, addRightCondNode, addRightSetNode,
                    addRightButtonMarginEnd
                )
            )
        }
    }

}

