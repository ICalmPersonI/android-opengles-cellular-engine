package com.calmperson.rule_registry.rule_view.animation_transition


import com.calmperson.rule_registry.rule_view.tree.RuleTree
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode

internal sealed class Action()

internal class AnimateSequence(
    val animators: Array<out Animate>
) : Action()
internal class AnimateParallel(
    val animators: Array<out Animate>
) : Action()

internal class Animate(
    val items: List<RuleTreeNode>,
    val duration: Long,
    val range: ((RuleTreeNode) -> Pair<Float, Float>)? = null,
    val ranges: List<Pair<Float, Float>>? = null,
    val onUpdate: ((RuleTreeNode, Float) -> Unit)? = null,
    val onStart: ((RuleTreeNode) -> Unit)? = null,
    val onEnd: ((RuleTreeNode) -> Unit)? = null,
)
internal class SnapshotChange(
    val snapshot: RuleTree?
) : Action()
internal class TransitionSequenceBuilder {
    private val actions = mutableListOf<Action>()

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

    fun build() = actions.toList()
}

internal class AnimationsBuilder {

    private val animations = mutableListOf<Animate>()

    fun animate(
        items: List<RuleTreeNode>,
        duration: Long = 300L,
        range: (RuleTreeNode) -> Pair<Float, Float>,
        onUpdate: ((RuleTreeNode, Float) -> Unit)? = null,
        onStart: ((RuleTreeNode) -> Unit)? = null,
        onEnd: ((RuleTreeNode) -> Unit)? = null,
    ) {
        animations += Animate(
            items = items,
            duration = duration,
            range = range,
            onUpdate = onUpdate,
            onStart = onStart,
            onEnd = onEnd
        )
    }

    fun animate(
        items: List<RuleTreeNode>,
        duration: Long = 300L,
        ranges: List<Pair<Float, Float>>,
        onUpdate: ((RuleTreeNode, Float) -> Unit)? = null,
        onStart: ((RuleTreeNode) -> Unit)? = null,
        onEnd: ((RuleTreeNode) -> Unit)? = null,
    ) {
        animations += Animate(
            items = items,
            duration = duration,
            ranges = ranges,
            onUpdate = onUpdate,
            onStart = onStart,
            onEnd = onEnd
        )
    }

    fun build(): Array<Animate> = animations.toTypedArray()
}

internal fun buildTransition(block: TransitionSequenceBuilder.() -> Unit): List<Action> {
    return TransitionSequenceBuilder().apply(block).build()
}