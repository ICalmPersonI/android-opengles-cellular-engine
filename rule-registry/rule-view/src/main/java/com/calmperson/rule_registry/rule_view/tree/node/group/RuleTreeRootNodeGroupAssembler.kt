package com.calmperson.rule_registry.rule_view.tree.node.group

import androidx.annotation.StringRes
import com.calmperson.resources.R
import com.calmperson.rule_registry.rule_view.tree.node.DomainId
import com.calmperson.rule_registry.rule_view.tree.node.InstanceId
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType.*
import com.calmperson.rule_registry.rule_view.tree.parser.RuleTreeNodeFactory


internal class RuleTreeRootNodeGroupAssembler {

    class Group(
        val nodes: List<RuleTreeNodeFactory>
    )

    companion object {

        fun assemble(
            domainId: DomainId,
            @StringRes textResId: Int,
            textArgs: Any? = null
        ): Group {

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
                    hasBackgroundColor = true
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
                    contentDescriptionResId = R.string.node_add_right,
                    drawableResId = R.drawable.plus,
                    hasBackgroundColor = true
                )
            }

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
                    hasBackgroundColor = false
                )
            }

            return Group(
                nodes = listOf(body, addRightButton, addRightButtonMarginEnd)
            )
        }
    }

}

