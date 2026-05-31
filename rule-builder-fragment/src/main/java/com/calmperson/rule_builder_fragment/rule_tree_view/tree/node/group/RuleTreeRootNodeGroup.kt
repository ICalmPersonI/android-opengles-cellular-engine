package com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.group

import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.DomainId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.InstanceId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RootAddRightButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RootNodeBody
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNode
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.Space
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.parser.RuleTreeNodeDummy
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
            text: String,
            backgroundColor: Int
        ): CreationResult {
            val addRightButtonMarginEndInstanceId = InstanceId(UUID.randomUUID())
            val addRightButtonMarginEnd = RuleTreeNodeDummy.RuleTreeIconNodeDummy { width, height, level ->
                Space(
                    domainId = domainId,
                    instanceId = addRightButtonMarginEndInstanceId,
                    width = width,
                    height = height,
                    level = level,
                    params = RuleTreeNode.Params(
                        isVisible = false,
                        scaleWidth = 0f
                    )
                )
            }
            val addRightButtonInstanceId = InstanceId(UUID.randomUUID())
            val addRightButton = RuleTreeNodeDummy.RuleTreeIconNodeDummy { width, height, level ->
                RootAddRightButton(
                    domainId = domainId,
                    instanceId = addRightButtonInstanceId,
                    width = width,
                    height = height,
                    level = level,
                    params = RuleTreeNode.Params(
                        isVisible = false,
                        scaleWidth = 0f,
                        backgroundColor = backgroundColor
                    )
                )
            }
            val bodyInstanceId = InstanceId(UUID.randomUUID())
            val body = RuleTreeNodeDummy.RuleTreeTextNodeDummy(text) { width, height, level ->
                RootNodeBody(
                    domainId = domainId,
                    instanceId = bodyInstanceId,
                    width = width,
                    height = height,
                    level = level,
                    params = RuleTreeNode.Params(
                        backgroundColor = backgroundColor,
                        isClickable = true,
                    ),
                    text = text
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

