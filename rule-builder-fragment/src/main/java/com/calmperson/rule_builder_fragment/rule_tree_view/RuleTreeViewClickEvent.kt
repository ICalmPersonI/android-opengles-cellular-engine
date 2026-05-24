package com.calmperson.rule_builder_fragment.rule_tree_view

import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.DomainId

sealed class RuleTreeViewClickEvent(
    val domainId: DomainId
) {

    class AddLeft(domainId: DomainId) : RuleTreeViewClickEvent(domainId)
    class RootAddRight(domainId: DomainId): RuleTreeViewClickEvent(domainId)
    class ActionNodeAddRight(domainId: DomainId) : RuleTreeViewClickEvent(domainId)
    class ConditionNodeThenBranchAddRight(domainId: DomainId) : RuleTreeViewClickEvent(domainId)
    class ConditionNodeElseBranchAddRight(domainId: DomainId) : RuleTreeViewClickEvent(domainId)
    class Edit(domainId: DomainId) : RuleTreeViewClickEvent(domainId)
    class Delete(domainId: DomainId) : RuleTreeViewClickEvent(domainId)

}