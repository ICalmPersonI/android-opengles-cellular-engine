package com.calmperson.rule_builder_fragment.rule_tree_view.tree

class RuleTreeMetrics(
    var verticalGap: Float,
    val nodeMetrics: NodeMetrics,
) {
    class NodeMetrics(
        var padding: Float,
        val defaultHeight: Float,
        val defaultWidth: Float
    )

}