package com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.group

import com.calmperson.rule_builder_fragment.R
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.DomainId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.InstanceId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNode
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNodeType.*
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.parser.RuleTreeNodeDummy
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.parser.RuleTreeNodeDummy.*
import java.util.UUID

class RuleTreeActionNodeGroup private constructor(
    members: List<InstanceId>,
) : RuleTreeNodeGroup(members) {

    class CreationResult(
        val group: RuleTreeActionNodeGroup,
        val nodes: List<RuleTreeNodeDummy>
    )

    companion object {

        fun create(
            domainId: DomainId,
            text: String
        ): CreationResult {
            val addRightButtonMarginEndInstanceId = InstanceId(UUID.randomUUID())
            val addRightButtonMarginEnd = RuleTreeIconNodeDummy(
                domainId = domainId,
                type = Space()
            ) { level, width, height, _, _ ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = addRightButtonMarginEndInstanceId,
                    type = Space(),
                    width = width,
                    height = height,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    backgroundColor = null,
                    onBackgroundColor = null,
                    text = null,
                    drawableResId = null
                )
            }
            val addRightButtonInstanceId = InstanceId(UUID.randomUUID())
            val addRightButton = RuleTreeIconNodeDummy(
                domainId = domainId,
                type = ActionNodeAddRightButton()
            ) { level, width, height, backgroundColor, onBackgroundColor ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = addRightButtonInstanceId,
                    type = ActionNodeAddRightButton(),
                    width = width,
                    height = height,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    backgroundColor = backgroundColor,
                    onBackgroundColor = onBackgroundColor,
                    text = null,
                    drawableResId = R.drawable.plus
                )
            }

            val bodyInstanceId = InstanceId(UUID.randomUUID())
            val body = RuleTreeTextNodeDummy(
                domainId = domainId,
                text = text,
                type = ActionNodeBody()
            ) { level, width, height, backgroundColor, onBackgroundColor ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = bodyInstanceId,
                    type = ActionNodeBody(),
                    width = width,
                    height = height,
                    level = level.toFloat(),
                    text = text,
                    drawableResId = null,
                    backgroundColor = backgroundColor,
                    onBackgroundColor = onBackgroundColor
                )
            }

            val deleteButtonInstanceId = InstanceId(UUID.randomUUID())
            val deleteButton = RuleTreeIconNodeDummy(
                domainId = domainId,
                type = DeleteButton()
            ) { level, width, height, backgroundColor, onBackgroundColor ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = deleteButtonInstanceId,
                    type = DeleteButton(),
                    width = width,
                    height = height,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    backgroundColor = backgroundColor,
                    onBackgroundColor = onBackgroundColor,
                    text = null,
                    drawableResId = R.drawable.trash
                )
            }
            val editButtonInstanceId = InstanceId(UUID.randomUUID())
            val editButton = RuleTreeIconNodeDummy(
                domainId = domainId,
                type = EditButton()
            ) { level, width, height, backgroundColor, onBackgroundColor ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = editButtonInstanceId,
                    type = EditButton(),
                    width = width,
                    height = height,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    backgroundColor = backgroundColor,
                    onBackgroundColor = onBackgroundColor,
                    text = null,
                    drawableResId = R.drawable.edit
                )
            }

            val addLeftButtonInstanceId = InstanceId(UUID.randomUUID())
            val addLeftButton = RuleTreeIconNodeDummy(
                domainId = domainId,
                type = ActionNodeAddLeftButton()
            ) { level, width, height, backgroundColor, onBackgroundColor ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = addLeftButtonInstanceId,
                    type = ActionNodeAddLeftButton(),
                    width = width,
                    height = height,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    backgroundColor = backgroundColor,
                    onBackgroundColor = onBackgroundColor,
                    text = null,
                    drawableResId = R.drawable.plus
                )
            }
            val addLeftButtonMarginStartInstanceId = InstanceId(UUID.randomUUID())
            val addLeftButtonMarginStart = RuleTreeIconNodeDummy(
                domainId = domainId,
                type = Space()
            ) { level, width, height, _, _ ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = addLeftButtonMarginStartInstanceId,
                    type = Space(),
                    width = width,
                    height = height,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    backgroundColor = null,
                    onBackgroundColor = null,
                    text = null,
                    drawableResId = null
                )
            }

            val group = RuleTreeActionNodeGroup(
                members = listOf(
                    addLeftButtonMarginStartInstanceId, addLeftButtonInstanceId,
                    deleteButtonInstanceId, editButtonInstanceId,
                    bodyInstanceId,
                    addRightButtonInstanceId, addRightButtonMarginEndInstanceId
                )
            )

            return CreationResult(
                group = group,
                nodes = listOf(
                    addLeftButtonMarginStart, addLeftButton,
                    deleteButton, editButton,
                    body,
                    addRightButton, addRightButtonMarginEnd
                )
            )
        }
    }

    override fun copy(): RuleTreeNodeGroup {
        return RuleTreeActionNodeGroup(members.toList())
    }


}