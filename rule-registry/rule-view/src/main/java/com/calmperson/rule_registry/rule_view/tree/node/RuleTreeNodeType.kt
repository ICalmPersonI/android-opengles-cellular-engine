package com.calmperson.rule_registry.rule_view.tree.node

import com.calmperson.cellular_engine.rule.api.node.RuleNodeType

internal sealed interface RuleTreeNodeType {

    sealed interface Button : RuleTreeNodeType {
        sealed interface Internal : Button
        sealed interface External : Button
    }

    sealed interface IconNode : RuleTreeNodeType
    sealed interface TextNode : RuleTreeNodeType

    sealed interface NodeGroupBody : TextNode

    sealed interface IconButton : IconNode {
        sealed interface Internal : IconButton, Button.Internal
        sealed interface External :  IconButton, Button.External
    }

    sealed interface TextButton : TextNode {
        sealed interface Internal : TextButton, Button.Internal
        sealed interface External : TextButton, Button.External
    }

    sealed interface AddNodeButton : TextButton.External {
        val nodeType: RuleNodeType
    }

    object ErrorMessage : TextButton.External
    object ShowErrorMessageButton : IconButton.Internal

    object EditButton : IconButton.External
    object DeleteButton : IconButton.External
    object SwapBranchesButton : IconButton.External

    object RootBody : NodeGroupBody
    class RootAddRightNodeButton(override val nodeType: RuleNodeType) : AddNodeButton

    object SetBody : NodeGroupBody
    class SetAddRightNodeButton(override val nodeType: RuleNodeType) : AddNodeButton

    object ActionBody : NodeGroupBody
    class ActionAddLeftNodeButton(override val nodeType: RuleNodeType) : AddNodeButton
    class ActionAddRightNodeButton(override val nodeType: RuleNodeType) : AddNodeButton

    class ConditionAddLeftNodeButton(override val nodeType: RuleNodeType) : AddNodeButton
    object ConditionPrefix : TextNode
    object ConditionBody : NodeGroupBody
    object ConditionThenBranchRoot : TextNode
    class ConditionThenBranchRootAddRightNodeButton(override val nodeType: RuleNodeType) : AddNodeButton
    object ConditionElseBranchRoot : TextNode
    class ConditionElseBranchRootAddRightNodeButton(override val nodeType: RuleNodeType) : AddNodeButton

    object Space : RuleTreeNodeType
    object EndBranch : RuleTreeNodeType

}