package com.calmperson.rule_registry.rule_view.tree.node

internal sealed class RuleTreeNodeType {
    sealed class IconNode : RuleTreeNodeType()
    sealed class TextNode : RuleTreeNodeType()

    sealed class IconButtonNode : IconNode()

    sealed class AddLeftIconButton : IconButtonNode()
    sealed class AddRightIconButton : IconButtonNode()

    class ErrorMessage : TextNode()
    class Space : RuleTreeNodeType()
    class EndBranchNode : RuleTreeNodeType()

    class EditIconButton : IconButtonNode()
    class DeleteIconButton : IconButtonNode()
    class SwapBranchesIconButton : IconButtonNode()
    class ShowErrorMessageButton : IconButtonNode()

    class RootBody : TextNode()
    class RootAddRightIconButton : AddRightIconButton()

    class ActionNodeAddLeftIconButton : AddLeftIconButton()
    class ActionNodeBody : TextNode()
    class ActionNodeAddRightIconButton : AddRightIconButton()

    class ConditionNodeAddLeftIconButton : AddLeftIconButton()
    class ConditionNodePrefix : TextNode()
    class ConditionNodeBody : TextNode()
    class ConditionNodeThenBranchRoot : TextNode()
    class ConditionNodeThenBranchRootAddRightIconButton : AddRightIconButton()
    class ConditionNodeElseBranchRoot : TextNode()
    class ConditionNodeElseBranchRootAddRightIconButton : AddRightIconButton()

}