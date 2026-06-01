package com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.group

import com.calmperson.rule_builder_fragment.R
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.DomainId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.InstanceId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNode
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNodeType.*
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.parser.RuleTreeNodeDummy
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.parser.RuleTreeNodeDummy.*
import java.util.UUID


class RuleTreeRootNodeGroup private constructor(
    members: List<InstanceId>,
) : RuleTreeNodeGroup(members) {

    class CreationResult(
        val group: RuleTreeRootNodeGroup,
        val nodes: List<RuleTreeNodeDummy>
    )

    companion object {

        fun create(
            domainId: DomainId,
            bodyText: String,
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
                type = RootAddRightButton()
            ) { level, width, height, backgroundColor, onBackgroundColor ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = addRightButtonInstanceId,
                    type = RootAddRightButton(),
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
                text = bodyText,
                type = RootBody()
            ) { level, width, height, backgroundColor, onBackgroundColor ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = bodyInstanceId,
                    type = RootBody(),
                    width = width,
                    height = height,
                    level = level.toFloat(),
                    isClickable = true,
                    text = bodyText,
                    backgroundColor = backgroundColor,
                    onBackgroundColor = onBackgroundColor,
                    drawableResId = null
                )
            }

            val group = RuleTreeRootNodeGroup(
                members = listOf(
                    bodyInstanceId,
                    addRightButtonInstanceId,
                    addRightButtonMarginEndInstanceId
                )
            )

            return CreationResult(
                group = group,
                nodes = listOf(body, addRightButton, addRightButtonMarginEnd)
            )
        }
    }

    override fun copy(): RuleTreeNodeGroup {
        return RuleTreeRootNodeGroup(members.toList())
    }

}

