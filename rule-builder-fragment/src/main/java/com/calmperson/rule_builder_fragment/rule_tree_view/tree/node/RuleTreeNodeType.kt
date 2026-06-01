package com.calmperson.rule_builder_fragment.rule_tree_view.tree.node

sealed class RuleTreeNodeType {
    sealed class IconNode : RuleTreeNodeType()
    sealed class TextNode : RuleTreeNodeType()

    sealed class ButtonNode : IconNode()

    sealed class AddLeftButton : ButtonNode()
    sealed class AddRightButton : ButtonNode()

    class Space : RuleTreeNodeType()

    class EditButton : ButtonNode()
    class DeleteButton : ButtonNode()

    class RootBody : TextNode()
    class RootAddRightButton : AddRightButton()

    class ActionNodeAddLeftButton : AddLeftButton()
    class ActionNodeBody : TextNode()
    class ActionNodeAddRightButton : AddRightButton()

    class ConditionNodeAddLeftButton : AddLeftButton()
    class ConditionNodePrefix : TextNode()
    class ConditionNodeBody : TextNode()
    class ConditionNodeThenBranchRoot : TextNode()
    class ConditionNodeThenBranchRootAddRightButton : AddRightButton()
    class ConditionNodeElseBranchRoot : TextNode()
    class ConditionNodeElseBranchRootAddRightButton : AddRightButton()

}