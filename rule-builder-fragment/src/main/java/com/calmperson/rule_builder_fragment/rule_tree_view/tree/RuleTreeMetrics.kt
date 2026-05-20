package com.calmperson.rule_builder_fragment.rule_tree_view.tree

class RuleTreeMetrics(
    var verticalGap: Float,
    val nodeMetrics: NodeMetrics,
) {
    class NodeMetrics(
        var paddingStart: Float,
        var paddingEnd: Float,
        var paddingTop: Float,
        var paddingBottom: Float,
        val defaultHeight: Float,
        val defaultWidth: Float
    )

}