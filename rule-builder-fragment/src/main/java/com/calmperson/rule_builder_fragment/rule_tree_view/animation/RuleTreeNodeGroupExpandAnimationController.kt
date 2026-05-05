package com.calmperson.rule_builder_fragment.rule_tree_view.animation

import android.animation.ValueAnimator
import android.graphics.PointF
import android.view.MotionEvent
import androidx.core.animation.addListener
import com.calmperson.rule_builder_fragment.rule_tree_view.RuleTreeIconNode
import com.calmperson.rule_builder_fragment.rule_tree_view.RuleTreeNode
import com.calmperson.rule_builder_fragment.rule_tree_view.RuleTreeUtils
import com.calmperson.rule_builder_fragment.rule_tree_view.RuleTreeView
import com.calmperson.rule_builder_fragment.rule_tree_view.Space
import java.util.UUID

class RuleTreeNodeGroupExpandAnimationController(private val view: RuleTreeView) {

    companion object {
        private const val ANIMATION_DURATION = 200L
    }

    private var animators = hashMapOf<UUID, ValueAnimator>()

    private var prev: UUID? = null

    fun handleEvent(event: MotionEvent, world: PointF, root: RuleTreeNode) {
        if (event.action != MotionEvent.ACTION_UP) return

        val curr = RuleTreeUtils.findNodeAt(root, world.x, world.y)?.id

        if (curr == prev) return

        prev?.let { prevId ->
            animateNodeGroup(root, prevId, expand = false)
        }

        curr?.let { currId ->
            animateNodeGroup(root, currId, expand = true)
        }

        prev = curr
    }

    private fun animateNodeGroup(root: RuleTreeNode, id: UUID, expand: Boolean) {
        RuleTreeUtils.findNodeGroupById(root, id)
            ?.toList()
            ?.filter { it is Space || it is RuleTreeIconNode }
            ?.let { group ->
                if (expand) {
                    startExpandAnimation(id, group, view)
                } else {
                    startCollapseAnimation(id, group, view)
                }
            }
    }

    fun startExpandAnimation(uuid: UUID, nodes: List<RuleTreeNode>, ruleTreeView: RuleTreeView) {
        val animator = animators[uuid]
        animator?.cancel()

        val valueFrom = nodes.first().scaleX
        val valueTo = 1f

        animators[uuid] = ValueAnimator.ofFloat(valueFrom, valueTo).apply {
            duration = ANIMATION_DURATION
            addUpdateListener {
                for (node in nodes) {
                    node.scaleX = it.animatedValue as Float
                }
                ruleTreeView.invalidate()
            }

            addListener(
                onStart = {
                    for (node in nodes) {
                        node.isVisible = true
                    }
                },
                onEnd = { animators.remove(uuid) }
            )

            start()
        }
    }

    fun startCollapseAnimation(uuid: UUID, nodes: List<RuleTreeNode>, ruleTreeView: RuleTreeView) {
        val animator = animators[uuid]
        animator?.cancel()

        val valueFrom = nodes.first().scaleX
        val valueTo = 0f
        animators[uuid] = ValueAnimator.ofFloat(valueFrom, valueTo).apply {
            duration = ANIMATION_DURATION
            addUpdateListener {
                for (node in nodes) {
                    node.scaleX = it.animatedValue as Float
                }
                ruleTreeView.invalidate()
            }

            addListener(
                onEnd = {
                    for (node in nodes) {
                        node.isVisible = false
                    }

                    animators.remove(uuid)
                }
            )

            start()
        }
    }

    fun cancelAll() {
        val it = animators.values.iterator()
        while (it.hasNext()) {
            val animator = it.next()
            animator.removeAllUpdateListeners()
            animator.cancel()
            it.remove()
        }
    }

}