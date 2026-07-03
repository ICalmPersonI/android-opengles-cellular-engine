package com.calmperson.rule_registry.rule_view

import com.calmperson.animation_transition_manager.AnimationTransitionExecutor
import com.calmperson.animation_transition_manager.buildTransition
import com.calmperson.rule_registry.rule_view.tree.RuleTree
import com.calmperson.rule_registry.rule_view.tree.RuleTreeUtils
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import it.unimi.dsi.fastutil.objects.ObjectArrayList

internal class AnimationTransitionManager(
    private val transitionExecutor: AnimationTransitionExecutor<RuleTree, RuleTreeNode>
) {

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
                    range = { node -> node.scaleWidth to 0f },
                    onUpdate = { node, value -> node.alpha = value; node.scaleWidth = value }
                )
            }

            val added = new.getNodesByDomainIds(diff.added)
            added.forEach { node -> node.scaleWidth = 0f }

            setSnapshot(new)
            parallel {
                animate(
                    items = added.filter(RuleTreeNode::isVisible),
                    range = { node -> node.scaleWidth to 1f },
                    onUpdate = { node, value -> node.alpha = value; node.scaleWidth = value }
                )

                animate(
                    items = newUnchanged,
                    ranges = newUnchanged
                        .zip(oldUnchanged)
                        .map { (new, old) ->
                            new.levelRatioFrom(old) to 1f
                        },
                    onUpdate = { node, value -> node.scaleLevel = value }
                )
            }

            newUnchanged.zip(oldUnchanged).forEach { (new, old) ->
                new.scaleHeight = old.scaleHeight
                new.scaleWidth = old.scaleWidth
                new.scaleInvalidHighlightHeight = old.scaleInvalidHighlightHeight
                new.scaleInvalidHighlightWidth = old.scaleInvalidHighlightWidth
            }

            setSnapshot(new)
            parallel {
                animate(
                    items = newUnchanged.filter { it.isVisible },
                    range = { node -> node.scaleWidth to 1f },
                    onUpdate = { node, value -> node.scaleWidth = value },
                )

                animate(
                    items = newUnchanged.filter { !it.isVisible },
                    range = { node -> node.scaleWidth to 0f },
                    onUpdate = { node, value -> node.scaleWidth = value },
                )

                animate(
                    items = newUnchanged.filter { it.isValid },
                    range = { node -> node.scaleInvalidHighlightWidth to 0f },
                    onUpdate = { node, value -> node.scaleInvalidHighlightWidth = value },
                )

                animate(
                    items = newUnchanged.filter { !it.isValid },
                    range = { node -> node.scaleInvalidHighlightWidth to 1f },
                    onUpdate = { node, value -> node.scaleInvalidHighlightWidth = value },
                )
            }

        }

        transitionExecutor.execute(transition)
    }

    private val scaleWidth = ObjectArrayList<Pair<Float, Float>>()
    private val ripple = ObjectArrayList<Pair<Float, Float>>()

    fun beginTransition(tree: RuleTree, block: () -> Unit) {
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
                    ranges = scaleWidth,
                    onUpdate = { node, value -> node.scaleWidth = value },
                )
                animate(
                    items = oldNodes,
                    ranges = ripple,
                    onUpdate = { node, value -> node.rippleProgress = value },
                )
            }
        }

        transitionExecutor.execute(
            actions = transition,
        )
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