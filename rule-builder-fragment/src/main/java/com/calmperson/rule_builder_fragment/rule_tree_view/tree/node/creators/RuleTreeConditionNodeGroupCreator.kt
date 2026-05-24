package com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.creators

import android.graphics.Color
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.AddLeftButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.Condition
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.DeleteButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.DomainId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.EditButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.ElseBranchAddRightButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.InstanceId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNode
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeTextNode
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.Space
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.ThenBranchAddRightButton
import java.util.UUID

object RuleTreeConditionNodeGroupCreator  {

    class CreationResult(
        val then: List<RuleTreeNode>,
        val `else`: List<RuleTreeNode>,
    )

    fun create(
        domainId: DomainId,
        prefixText: String,
        condition: String,
        thenBranchText: String,
        elseBranchText: String,
        depth: Int,
        backgroundColor: Int,
    ): CreationResult {
        val thenBranchAddRightButtonMarginEnd = Space(
            domainId = domainId,
            instanceId = InstanceId(UUID.randomUUID()),
            depth = depth,
            isVisible = false,
            scaleX = 0f
        )
        val thenBranchAddRightButtonButton = ThenBranchAddRightButton(
            domainId = domainId,
            instanceId = InstanceId(UUID.randomUUID()),
            depth = depth,
            backgroundColor = backgroundColor,
            isVisible = false,
            scaleX = 0f
        )
        val thenBranchRoot = RuleTreeTextNode(
            domainId = domainId,
            instanceId = InstanceId(UUID.randomUUID()),
            depth = depth,
            text = thenBranchText,
            backgroundColor = Color.TRANSPARENT,
            isClickable = false
        )

        val elseBranchAddRightButtonMarginEnd = Space(
            domainId = domainId,
            instanceId = InstanceId(UUID.randomUUID()),
            depth = depth,
            isVisible = false,
            scaleX = 0f
        )
        val elseBranchAddRightButtonButton = ElseBranchAddRightButton(
            domainId = domainId,
            instanceId = InstanceId(UUID.randomUUID()),
            depth = depth,
            backgroundColor = backgroundColor,
            isVisible = false,
            scaleX = 0f
        )
        val elseBranchRoot = RuleTreeTextNode(
            domainId = domainId,
            instanceId = InstanceId(UUID.randomUUID()),
            depth = depth,
            text = elseBranchText,
            backgroundColor = Color.TRANSPARENT,
            isClickable = false
        )

        val prefix = RuleTreeTextNode(
            domainId = domainId,
            instanceId = InstanceId(UUID.randomUUID()),
            depth = depth,
            text = prefixText,
            backgroundColor = Color.TRANSPARENT,
            isClickable = false
        )

        val deleteButton = DeleteButton(
            domainId = domainId,
            instanceId = InstanceId(UUID.randomUUID()),
            depth = depth,
            backgroundColor = backgroundColor,
            isVisible = false,
            scaleX = 0f
        )
        val editButton = EditButton(
            domainId = domainId,
            instanceId = InstanceId(UUID.randomUUID()),
            depth = depth,
            backgroundColor = backgroundColor,
            isVisible = false,
            scaleX = 0f
        )

        val addLeftButton = AddLeftButton(
            domainId = domainId,
            instanceId = InstanceId(UUID.randomUUID()),
            depth = depth,
            backgroundColor = backgroundColor,
            isVisible = false,
            scaleX = 0f
        )
        val addLeftButtonMarginStart = Space(
            domainId = domainId,
            instanceId = InstanceId(UUID.randomUUID()),
            depth = depth,
            isVisible = false,
            scaleX = 0f
        )

        val condition = Condition(
            domainId = domainId,
            instanceId = InstanceId(UUID.randomUUID()),
            depth = depth,
            text = condition,
            backgroundColor = backgroundColor,

            prefixId = prefix.instanceId,
            thenBranchRootId = thenBranchRoot.instanceId,
            elseBranchRootId = elseBranchRoot.instanceId
        )


        return CreationResult(
            then = listOf(
                addLeftButtonMarginStart, addLeftButton,
                editButton, deleteButton,
                prefix, condition,
                thenBranchRoot, thenBranchAddRightButtonButton, thenBranchAddRightButtonMarginEnd
            ),
            `else` = listOf(
                elseBranchRoot, elseBranchAddRightButtonButton, elseBranchAddRightButtonMarginEnd
            ),
        )
    }

}
