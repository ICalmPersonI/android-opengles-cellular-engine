package com.calmperson.rule_registry.rule_view.tree.node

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

    sealed interface AddNodeButton : IconButton.External

    object ErrorMessage : TextButton.External
    object ShowErrorMessageButton : IconButton.Internal

    object EditButton : IconButton.External
    object DeleteButton : IconButton.External
    object SwapBranchesButton : IconButton.External

    object RootBody : NodeGroupBody
    object RootAddRightNodeButton : AddNodeButton

    object SetBody : NodeGroupBody
    object SetAddRightNodeButton : AddNodeButton

    object ActionBody : NodeGroupBody
    object ActionAddLeftNodeButton : AddNodeButton
    object ActionAddRightNodeButton : AddNodeButton

    object ConditionAddLeftNodeButton : AddNodeButton
    object ConditionPrefix : TextNode
    object ConditionBody : NodeGroupBody
    object ConditionThenBranchRoot : TextNode
    object ConditionThenBranchRootAddRightNodeButton : AddNodeButton
    object ConditionElseBranchRoot : TextNode
    object ConditionElseBranchRootAddRightNodeButton : AddNodeButton

    object Space : RuleTreeNodeType
    object EndBranch : RuleTreeNodeType

}