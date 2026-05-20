package com.calmperson.rule_builder_fragment.rule_tree_view.transition

import com.calmperson.rule_builder_fragment.rule_tree_view.tree.RuleTree
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNode

sealed class RuleTreeTransitionAction()

class AnimateSequence(
    val animators: Array<out Animate>
) : RuleTreeTransitionAction()
class AnimateParallel(
    val animators: Array<out Animate>
) : RuleTreeTransitionAction()

class Animate(
    val nodes: List<RuleTreeNode>,
    val duration: Long,
    val range: (RuleTreeNode) -> Pair<Float, Float>,
    val onUpdate: ((RuleTreeNode, Float) -> Unit)? = null,
    val onStart: ((RuleTreeNode) -> Unit)? = null,
    val onEnd: ((RuleTreeNode) -> Unit)? = null,
)
class SnapshotChange(
    val snapshot: RuleTree?
) : RuleTreeTransitionAction()

class CancelAll() : RuleTreeTransitionAction()


class TransitionSequenceBuilder {
    private val actions = mutableListOf<RuleTreeTransitionAction>()

    fun sequence(block: AnimationsBuilder.() -> Unit) {
        val builder = AnimationsBuilder()
        builder.block()

        actions += AnimateSequence(builder.build())
    }

    fun parallel(block: AnimationsBuilder.() -> Unit) {
        val builder = AnimationsBuilder()
        builder.block()

        actions += AnimateParallel(builder.build())
    }


    fun setSnapshot(snapshot: RuleTree?) {
        actions += SnapshotChange(snapshot)
    }

    fun cancelAll() {
        actions += CancelAll()
    }

    fun build() = actions.toList()
}

class AnimationsBuilder {

    private val animations = mutableListOf<Animate>()

    fun animate(
        nodes: List<RuleTreeNode>,
        duration: Long = 300L,
        range: (RuleTreeNode) -> Pair<Float, Float>,
        onUpdate: ((RuleTreeNode, Float) -> Unit)? = null,
        onStart: ((RuleTreeNode) -> Unit)? = null,
        onEnd: ((RuleTreeNode) -> Unit)? = null,
    ) {
        animations += Animate(
            nodes,
            duration,
            range,
            onUpdate,
            onStart,
            onEnd
        )
    }

    fun build(): Array<Animate> = animations.toTypedArray()
}

fun buildTransition(block: TransitionSequenceBuilder.() -> Unit): List<RuleTreeTransitionAction> {
    return TransitionSequenceBuilder().apply(block).build()
}