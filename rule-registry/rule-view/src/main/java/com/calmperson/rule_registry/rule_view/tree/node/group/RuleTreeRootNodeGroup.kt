package com.calmperson.rule_registry.rule_view.tree.node.group

import androidx.annotation.StringRes
import com.calmperson.resources.R
import com.calmperson.rule_registry.rule_view.tree.node.DomainId
import com.calmperson.rule_registry.rule_view.tree.node.InstanceId
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType.*
import com.calmperson.rule_registry.rule_view.tree.parser.RuleTreeNodeFactory


internal class RuleTreeRootNodeGroup private constructor(
    members: List<InstanceId>,
) : RuleTreeNodeGroup(members) {

    class CreationResult(
        val group: RuleTreeRootNodeGroup,
        val nodes: List<RuleTreeNodeFactory>
    )

    companion object {

        fun create(
            domainId: DomainId,
            @StringRes textResId: Int,
            textArgs: Any? = null
        ): CreationResult {
            val addRightButtonMarginEndInstanceId = InstanceId.next()
            val addRightButtonMarginEnd = RuleTreeNodeFactory { level ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = addRightButtonMarginEndInstanceId,
                    type = Space(),
                    level = level.toFloat(),
                    isClickable = false,
                    isVisible = false,
                    scaleWidth = 0f,
                    textResId = null,
                    textArgs = null,
                    contentDescriptionResId = null,
                    contentDescriptionArgs = null,
                    drawableResId = null,
                    hasBackgroundColor = false
                )
            }

            val addRightButtonInstanceId = InstanceId.next()
            val addRightButton = RuleTreeNodeFactory { level ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = addRightButtonInstanceId,
                    type = RootAddRightIconButton(),
                    level = level.toFloat(),
                    isVisible = false,
                    scaleWidth = 0f,
                    textResId = null,
                    textArgs = null,
                    contentDescriptionResId = R.string.node_add_right,
                    contentDescriptionArgs = null,
                    drawableResId = R.drawable.plus,
                    hasBackgroundColor = true
                )
            }

            val bodyInstanceId = InstanceId.next()
            val body = RuleTreeNodeFactory { level ->
                RuleTreeNode(
                    domainId = domainId,
                    instanceId = bodyInstanceId,
                    type = RootBody(),
                    level = level.toFloat(),
                    isClickable = true,
                    textResId = textResId,
                    textArgs = textArgs,
                    contentDescriptionResId = textResId,
                    contentDescriptionArgs = textArgs,
                    drawableResId = null,
                    hasBackgroundColor = true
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

