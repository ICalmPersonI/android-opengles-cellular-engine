package com.calmperson.rule_registry.rule_view.animation_transition

import com.calmperson.rule_registry.rule_view.RuleView
import com.calmperson.rule_registry.rule_view.tree.RuleTree
import com.calmperson.rule_registry.rule_view.tree.RuleTreeUtils
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import it.unimi.dsi.fastutil.objects.ObjectArrayList

internal class AnimationTransitionManager(view: RuleView) {

    companion object {
        private const val ANIMATION_DURATION_MS = 250L
    }

    private val executor = AnimationTransitionExecutor(view)

    val snapshot: RuleTree?
        get() = executor.snapshot

    fun cancelAll() {
        executor.cancelAll()
    }

    fun beginDataChangedTransition(old: RuleTree, new: RuleTree) {
        val diff = RuleTreeUtils.computeDiff(
            old = old.groups.keys,
            new = new.groups.keys
        )

        val transition = buildTransition {

            val oldUnchanged = old.getNodesByDomainIds(diff.unchanged)
            val newUnchanged = new.getNodesByDomainIds(diff.unchanged)

            val removed = old.getNodesByDomainIds(diff.removed)

            setSnapshot(old)
            parallel {
                animate(
                    items = removed,
                    duration = ANIMATION_DURATION_MS,
                    range = { node -> node.scaleWidth to 0f },
                    onUpdate = { node, value -> node.alpha = value; node.scaleWidth = value }
                )
            }

            val added = new.getNodesByDomainIds(diff.added)
            added.forEach { node -> node.scaleWidth = 0f }

            val ranges0 = newUnchanged.zip(oldUnchanged).map { (new, old) -> new.levelRatioFrom(old) to 1f }
            val ranges1 = newUnchanged.zip(oldUnchanged).map { (new, old) -> old.scaleWidth to new.scaleWidth }
            val ranges2 = newUnchanged.zip(oldUnchanged).map { (new, old) -> old.invalidHighlightProgress to new.invalidHighlightProgress }

            newUnchanged.zip(oldUnchanged).forEach { (new, old) ->
                new.scaleWidth = old.scaleWidth
                new.invalidHighlightProgress = old.invalidHighlightProgress
            }

            setSnapshot(new)
            sequence {
                animate(
                    items = newUnchanged,
                    duration = ANIMATION_DURATION_MS,
                    ranges = ranges0,
                    onUpdate = { node, value -> node.scaleLevel = value }
                )

                animate(
                    items = added.filter(RuleTreeNode::isVisible),
                    duration = ANIMATION_DURATION_MS,
                    range = { node -> node.scaleWidth to 1f },
                    onUpdate = { node, value -> node.alpha = value; node.scaleWidth = value }
                )

            }

            parallel {
                animate(
                    items = newUnchanged,
                    duration = ANIMATION_DURATION_MS,
                    ranges = ranges1,
                    onUpdate = { node, value -> node.scaleWidth = value },
                )

                animate(
                    items = newUnchanged,
                    duration = ANIMATION_DURATION_MS,
                    ranges = ranges2,
                    onUpdate = { node, value -> node.invalidHighlightProgress = value },
                )
            }

        }

        executor.execute(transition)
    }

    private val scaleWidth = ObjectArrayList<Pair<Float, Float>>()
    private val ripple = ObjectArrayList<Pair<Float, Float>>()

    fun beginStateChangeTransition(tree: RuleTree, block: () -> Unit) {
        val oldState = tree.copy()
        block.invoke()
        val newState = tree.copy()

        val oldNodes = oldState.nodes
        val newNodes = newState.nodes

        if (oldNodes.size != newNodes.size) throw IllegalStateException()
        val size = oldNodes.size
        composeDiff(oldNodes, newNodes, size)

        val transition = buildTransition {
            setSnapshot(oldState)
            parallel {
                animate(
                    items = oldNodes,
                    duration = ANIMATION_DURATION_MS,
                    ranges = scaleWidth,
                    onUpdate = { node, value -> node.scaleWidth = value },
                )
                animate(
                    items = oldNodes,
                    duration = ANIMATION_DURATION_MS,
                    ranges = ripple,
                    onUpdate = { node, value -> node.rippleProgress = value },
                )
            }
        }

        executor.execute(transition)
    }

    private fun composeDiff(old: List<RuleTreeNode>, new: List<RuleTreeNode>, size: Int) {
        scaleWidth.clear()
        ripple.clear()

        var i = 0
        while (i < size) {
            val oldNode = old[i]
            val newNode = new[i]

            scaleWidth.add(oldNode.scaleWidth to newNode.scaleWidth)
            ripple.add(oldNode.rippleProgress to newNode.rippleProgress)

            i++
        }
    }

}