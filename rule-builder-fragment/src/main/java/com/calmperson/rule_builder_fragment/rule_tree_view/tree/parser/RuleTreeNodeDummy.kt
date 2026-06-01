package com.calmperson.rule_builder_fragment.rule_tree_view.tree.parser

import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.DomainId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNodeType

sealed class RuleTreeNodeDummy(
    val domainId: DomainId,
    val type: RuleTreeNodeType,
    val factory: RuleTreeNodeFactory
) {
    class RuleTreeTextNodeDummy(
        val text: String,
        domainId: DomainId,
        type: RuleTreeNodeType,
        factory: RuleTreeNodeFactory
    ) : RuleTreeNodeDummy(domainId, type, factory)
    class RuleTreeIconNodeDummy(
        domainId: DomainId,
        type: RuleTreeNodeType,
        factory: RuleTreeNodeFactory
    ) : RuleTreeNodeDummy(domainId, type, factory)
}