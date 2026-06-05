package com.calmperson.rule_registry.rule_view.tree.node.group

import com.calmperson.resources.R
import com.calmperson.rule_registry.rule_view.tree.node.DomainId
import com.calmperson.rule_registry.rule_view.tree.node.InstanceId
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType.*
import com.calmperson.rule_registry.rule_view.tree.parser.RuleTreeNodeDummy

internal class RuleTreeActionNodeGroup private constructor(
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
            val addRightButtonMarginEndInstanceId = InstanceId.next()
            val addRightButtonMarginEnd = RuleTreeNodeDummy.RuleTreeIconNodeDummy(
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
            val addRightButtonInstanceId = InstanceId.next()
            val addRightButton = RuleTreeNodeDummy.RuleTreeIconNodeDummy(
                domainId = domainId,
                type = ActionNodeAddRightIconButton()
            ) { level, width, height, backgroundColor, onBackgroundColor ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = addRightButtonInstanceId,
                    type = ActionNodeAddRightIconButton(),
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

            val bodyInstanceId = InstanceId.next()
            val body = RuleTreeNodeDummy.RuleTreeTextNodeDummy(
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

            val deleteButtonInstanceId = InstanceId.next()
            val deleteButton = RuleTreeNodeDummy.RuleTreeIconNodeDummy(
                domainId = domainId,
                type = DeleteIconButton()
            ) { level, width, height, backgroundColor, onBackgroundColor ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = deleteButtonInstanceId,
                    type = DeleteIconButton(),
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
            val editButtonInstanceId = InstanceId.next()
            val editButton = RuleTreeNodeDummy.RuleTreeIconNodeDummy(
                domainId = domainId,
                type = EditIconButton()
            ) { level, width, height, backgroundColor, onBackgroundColor ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = editButtonInstanceId,
                    type = EditIconButton(),
                    width = width,
                    height = height,
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    backgroundColor = backgroundColor,
                    onBackgroundColor = onBackgroundColor,
                    text = null,
                    drawableResId = R.drawable.pencil
                )
            }

            val addLeftButtonInstanceId = InstanceId.next()
            val addLeftButton = RuleTreeNodeDummy.RuleTreeIconNodeDummy(
                domainId = domainId,
                type = ActionNodeAddLeftIconButton()
            ) { level, width, height, backgroundColor, onBackgroundColor ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = addLeftButtonInstanceId,
                    type = ActionNodeAddLeftIconButton(),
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
            val addLeftButtonMarginStartInstanceId = InstanceId.next()
            val addLeftButtonMarginStart = RuleTreeNodeDummy.RuleTreeIconNodeDummy(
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
                    editButton, deleteButton,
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