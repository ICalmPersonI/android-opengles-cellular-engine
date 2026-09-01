package com.calmperson.rule_registry.rule_view.animation_transition

import com.calmperson.rule_registry.rule_view.RuleView
import com.calmperson.rule_registry.rule_view.animation_transition.AnimationRange.Companion.to
import com.calmperson.rule_registry.rule_view.tree.RuleTree
import com.calmperson.rule_registry.rule_view.tree.RuleTreeUtils
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import kotlin.uuid.ExperimentalUuidApi

internal class AnimationTransitionManager(view: RuleView) {

    companion object {
        private const val ANIMATION_DURATION_MS = 200L
    }

    private val executor = AnimationTransitionExecutor(view)

    val snapshot: RuleTree?
        get() = executor.snapshot

    private val removed = ObjectArrayList<RuleTreeNode>()
    private val added = ObjectArrayList<RuleTreeNode>()
    private val oldUnchanged = ObjectArrayList<RuleTreeNode>()
    private val newUnchanged = ObjectArrayList<RuleTreeNode>()

    private val ranges0 = ObjectArrayList<AnimationRange>()
    private val ranges1 = ObjectArrayList<AnimationRange>()
    private val ranges2 = ObjectArrayList<AnimationRange>()


    fun cancelAll() {
        clearAllBuffers()
        executor.cancelAll()
    }

    fun clearAllBuffers() {
        removed.clear()
        added.clear()
        oldUnchanged.clear()
        newUnchanged.clear()

        ranges0.clear()
        ranges1.clear()
        ranges2.clear()
    }

    @OptIn(ExperimentalUuidApi::class)
    fun animateDataChangeTransition(old: RuleTree, new: RuleTree) {
        val diff = RuleTreeUtils.computeDiff(
            old = old.groups,
            new = new.groups
        )

        clearAllBuffers()

        old.getNodes(diff.removed, removed)
        new.getNodes(diff.added, added)

        old.getNodes(diff.unchanged, oldUnchanged)
        new.getNodes(diff.unchanged, newUnchanged)

        if (oldUnchanged.size != newUnchanged.size) throw IllegalStateException()
        val size = oldUnchanged.size
        var i = 0
        while (i < size) {
            val new = newUnchanged[i]
            val old = oldUnchanged[i]

            ranges0.add(new.levelRatioFrom(old) to 1f)
            ranges1.add(old.scaleWidth to new.scaleWidth)
            ranges2.add(old.invalidHighlightProgress to new.invalidHighlightProgress)

            new.scaleWidth = old.scaleWidth
            new.invalidHighlightProgress = old.invalidHighlightProgress
            i++
        }

        val transition = buildTransition {

            setSnapshot(old)
            parallel {
                animate(
                    items = removed,
                    duration = ANIMATION_DURATION_MS,
                    range = { node -> node.scaleWidth to 0f },
                    onUpdate = { node, value -> node.alpha = value; node.scaleWidth = value }
                )
            }

            setSnapshot(new)
            sequence {
                animate(
                    items = newUnchanged,
                    duration = ANIMATION_DURATION_MS,
                    ranges = ranges0,
                    onUpdate = { node, value -> node.scaleLevel = value }
                )

                added.forEach { node -> node.scaleWidth = 0f }
                animate(
                    items = added.filter(RuleTreeNode::isVisible),
                    duration = ANIMATION_DURATION_MS,
                    range = { _ -> 0f to 1f },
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

    fun withAnimatedStateChange(tree: RuleTree, block: () -> Unit) {
        val oldState = tree.copy()
        block.invoke()
        val newState = tree.copy()

        val oldNodes = oldState.nodes
        val newNodes = newState.nodes

        clearAllBuffers()

        if (oldNodes.size != newNodes.size) throw IllegalStateException()
        val size = oldNodes.size
        var i = 0
        while (i < size) {
            val old = oldNodes[i]
            val new = newNodes[i]

            ranges0.add(old.scaleWidth to new.scaleWidth)
            ranges1.add(old.rippleProgress to new.rippleProgress)

            i++
        }

        val transition = buildTransition {
            setSnapshot(oldState)
            parallel {
                animate(
                    items = oldNodes,
                    duration = ANIMATION_DURATION_MS,
                    ranges = ranges0,
                    onUpdate = { node, value -> node.scaleWidth = value },
                )
                animate(
                    items = oldNodes,
                    duration = ANIMATION_DURATION_MS,
                    ranges = ranges1,
                    onUpdate = { node, value -> node.rippleProgress = value },
                )
            }
        }

        executor.execute(transition)
    }

}