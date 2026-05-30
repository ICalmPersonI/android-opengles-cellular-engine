package com.calmperson.rule_builder_fragment.rule_tree_view.tree.parser

interface NodeMeasurer {
    fun measureWidth(dummy: RuleTreeNodeDummy): Float
    fun measureHeight(dummy: RuleTreeNodeDummy): Float
}