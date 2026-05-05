package com.calmperson.rule_builder_fragment.rule_tree_view.animation

import android.animation.ValueAnimator
import android.graphics.PointF
import android.view.MotionEvent
import androidx.core.animation.addListener
import com.calmperson.rule_builder_fragment.rule_tree_view.RuleTreeNode
import com.calmperson.rule_builder_fragment.rule_tree_view.RuleTreeUtils
import com.calmperson.rule_builder_fragment.rule_tree_view.RuleTreeView
import java.util.UUID

class RuleTreeNodePressAnimationController(private val view: RuleTreeView) {

    companion object {
        private const val ANIMATION_DURATION = 150L
    }

    private var pressedNode: RuleTreeNode? = null
    private var animators = hashMapOf<UUID, ValueAnimator>()

    fun handleEvent(event: MotionEvent, world: PointF, root: RuleTreeNode) {
        val currentNode = RuleTreeUtils.findNodeAt(root, world.x, world.y)
        currentNode?.let { it.pressedX = world.x; it.pressedY = world.y }

        when (event.action) {

            MotionEvent.ACTION_DOWN -> {
                if (currentNode != null && RuleTreeUtils.isPointInPolygon(world.x, world.y, currentNode.bounds)) {
                    pressedNode = currentNode
                    startRippleAnimation(currentNode)
                }
            }

            MotionEvent.ACTION_UP -> {
                pressedNode?.let { activeNode ->
                    finishRippleAnimation(activeNode)
                    pressedNode = null
                }
            }

            else -> {
                pressedNode?.let { activeNode ->
                    if (!RuleTreeUtils.isPointInPolygon(world.x, world.y, activeNode.bounds)) {
                        finishRippleAnimation(activeNode)
                        pressedNode = null
                    }
                }
            }

        }
    }

    private fun startRippleAnimation(node: RuleTreeNode) {
        val animator = animators[node.id]
        animator?.cancel()

        node.isPressed = true

        animators[node.id] = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = ANIMATION_DURATION
            addUpdateListener {
                node.rippleProgress = it.animatedValue as Float
                view.invalidate()
            }

            addListener(
                onStart = { node.isPressed = true },
                onEnd = { animators.remove(node.id) }
            )

            start()
        }
    }

    private fun finishRippleAnimation(node: RuleTreeNode) {
        val animator = animators[node.id]
        animator?.cancel()

        animators[node.id] = ValueAnimator.ofFloat(1f, 0f).apply {
            duration = ANIMATION_DURATION
            addUpdateListener {
                node.rippleProgress = it.animatedValue as Float
                view.invalidate()
            }

            addListener(
                onCancel = { node.isPressed = false },
                onEnd = {
                    node.isPressed = false
                    animators.remove(node.id)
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