package com.calmperson.rule_builder_fragment.rule_tree_view.tree.parser

sealed class RuleTreeNodeDummy(val factory: RuleTreeNodeFactory) {

    class RuleTreeTextNodeDummy(val text: String, factory: RuleTreeNodeFactory) : RuleTreeNodeDummy(factory)
    class RuleTreeIconNodeDummy(factory: RuleTreeNodeFactory) : RuleTreeNodeDummy(factory)

}