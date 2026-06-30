package com.calmperson.rule_registry.rule_view

import com.calmperson.animation_transition_manager.AnimationTransitionExecutor
import com.calmperson.animation_transition_manager.buildTransition
import com.calmperson.rule_registry.rule_view.tree.RuleTree
import com.calmperson.rule_registry.rule_view.tree.RuleTreeUtils
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType
import it.unimi.dsi.fastutil.objects.ObjectArrayList

internal class AnimationTransitionManager(
    private val transitionExecutor: AnimationTransitionExecutor<RuleTree, RuleTreeNode>
) {

    fun beginDataChange(old: RuleTree, new: RuleTree) {
        val diff = RuleTreeUtils.computeDiff(
            old = old.groups.keys,
            new = new.groups.keys
        )

        val transition = buildTransition {

            val oldCopyRemoved = old.getNodesByDomainIds(diff.removed)
            val oldCopyUnchanged = old.getNodesByDomainIds(diff.unchanged)

            setSnapshot(old)
            parallel {
                animate(
                    items = oldCopyRemoved,
                    range = { node -> node.scaleWidth to 0f },
                    onUpdate = { node, value -> node.alpha = value; node.scaleWidth = value },
                    onEnd = { node -> node.isVisible = false }
                )
            }


            val newCopyAdded = new.getNodesByDomainIds(diff.added)
            val newCopyUnchanged = new.getNodesByDomainIds(diff.unchanged)

            newCopyAdded.forEach { node -> node.scaleWidth = 0f }
            new.nodes
                .filter { node -> node.type is RuleTreeNodeType.ShowErrorMessageButton }
                .forEach { node -> node.scaleWidth = 0f }

            setSnapshot(new)
            parallel {
                animate(
                    items = new.nodes.filter(RuleTreeNode::isVisible),
                    range = { node -> node.scaleWidth to 1f },
                    onUpdate = { node, value -> node.alpha = value; node.scaleWidth = value }
                )

                animate(
                    items = newCopyUnchanged,
                    ranges = newCopyUnchanged
                        .zip(oldCopyUnchanged)
                        .map { (new, old) ->
                            new.levelRatioFrom(old) to 1f
                        },
                    onUpdate = { node, value -> node.scaleLevel = value }
                )
            }

        }

        transitionExecutor.execute(transition)
    }

    fun beginStateChange(old: RuleTree, new: RuleTree, size: Int) {

        val oldNodes = old.nodes
        val newNodes = new.nodes

        val level = ObjectArrayList<Pair<Float, Float>>(size)
        val scaleWidth = ObjectArrayList<Pair<Float, Float>>(size)
        val ripple = ObjectArrayList<Pair<Float, Float>>(size)

        var i = 0
        while (i < size) {
            val oldNode = oldNodes[i]
            val newNode = newNodes[i]
            val levelRatio = newNode.levelRatioFrom(oldNode)

            level.add(levelRatio to 1f)
            scaleWidth.add(oldNode.scaleWidth to newNode.scaleWidth)
            ripple.add(oldNode.rippleProgress to newNode.rippleProgress)

            if (newNode.isVisible) {
                oldNode.isVisible = true
            }
            if (newNode.isPressed) {
                oldNode.isPressed = true
            }

            i++
        }

        val transition = buildTransition {
            setSnapshot(old)
            parallel {
                animate(
                    items = oldNodes,
                    ranges = level,
                    onUpdate = { node, value -> node.scaleLevel = value },
                )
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
            onEnd = {
                var i = 0
                while (i < size) {
                    val oldNode = oldNodes[i]
                    val newNode = newNodes[i]

                    if (!newNode.isVisible) {
                        oldNode.isVisible = false
                    }
                    if (!newNode.isPressed) {
                        oldNode.isPressed = false
                    }

                    i++
                }
            }
        )
    }


}