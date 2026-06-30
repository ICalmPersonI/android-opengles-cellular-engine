package com.calmperson.rule_registry.rule_view.tree.node

internal sealed class RuleTreeNodeType {
    sealed class IconNode : RuleTreeNodeType()
    sealed class TextNode : RuleTreeNodeType()

    sealed class NodeGroupBody : TextNode()

    sealed class IconButton : IconNode() {
        sealed class Internal : IconButton()
        sealed class External : IconButton()
    }

    sealed class AddRightIconButton : IconButton.External()
    sealed class AddLeftIconButton : IconButton.External()

    class ErrorMessage : TextNode()
    class ShowErrorMessageButton : IconButton.Internal()

    class EditIconButton : IconButton.External()
    class DeleteIconButton : IconButton.External()
    class SwapBranchesIconButton : IconButton.External()

    class RootBody : NodeGroupBody()
    class RootAddRightIconButton : AddRightIconButton()

    class ActionAddLeftIconButton : AddLeftIconButton()
    class ActionBody : NodeGroupBody()
    class ActionAddRightIconButton : AddRightIconButton()

    class ConditionAddLeftIconButton : AddLeftIconButton()
    class ConditionPrefix : TextNode()
    class ConditionBody : NodeGroupBody()
    class ConditionThenBranchRoot : TextNode()
    class ConditionThenBranchRootAddRightIconButton : AddRightIconButton()
    class ConditionElseBranchRoot : TextNode()
    class ConditionElseBranchRootAddRightIconButton : AddRightIconButton()

    class Space : RuleTreeNodeType()
    class EndBranch : RuleTreeNodeType()

}