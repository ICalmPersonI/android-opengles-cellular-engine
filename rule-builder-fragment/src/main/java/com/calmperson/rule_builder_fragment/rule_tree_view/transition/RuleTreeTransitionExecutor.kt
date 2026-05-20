package com.calmperson.rule_builder_fragment.rule_tree_view.transition

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ValueAnimator
import android.view.View
import androidx.core.animation.addListener
import com.calmperson.rule_builder_fragment.rule_tree_view.RuleTreeView
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.RuleTree
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNode

class RuleTreeTransitionExecutor(private val view: RuleTreeView) {

    private var animatorSet: AnimatorSet? = null

    private var _snapshot: RuleTree? = null
    val snapshot: RuleTree?
        get() = _snapshot

    fun execute(actions: List<RuleTreeTransitionAction>) {
        animatorSet?.removeAllListeners()
        animatorSet?.cancel()
        _snapshot = null
        view.invalidate()

        val animatorSequence = mutableListOf<Animator>()

        for (action in actions) {
            when (action) {

                is AnimateSequence -> {
                    for (anim in action.animators) {
                        val animators = mutableListOf<Animator>()

                        for (node in anim.nodes) {
                            animators += node.createAnimator(anim, view)
                        }

                        animatorSequence += AnimatorSet().apply {
                            playTogether(animators)
                        }
                    }
                }

                is AnimateParallel -> {
                    val animators = mutableListOf<Animator>()
                    for (anim in action.animators) {
                        for (node in anim.nodes) {
                            animators += node.createAnimator(anim, view)
                        }
                    }

                    animatorSequence += AnimatorSet().apply {
                        playTogether(animators)
                    }
                }

                is SnapshotChange -> {
                    val animator = ValueAnimator.ofFloat(0f, 1f).apply {
                        duration = 0
                        addUpdateListener {
                            _snapshot = action.snapshot
                            view.invalidate()
                        }
                    }
                    animatorSequence += animator
                }

                is CancelAll -> {

                }

            }

        }

        animatorSet = AnimatorSet().apply {
            playSequentially(animatorSequence)
            addListener(onEnd = { _snapshot = null; view.invalidate() })
            start()
        }
    }

    fun cancelAll() {
        animatorSet?.removeAllListeners()
        animatorSet?.cancel()
        _snapshot = null
    }

    private fun RuleTreeNode.createAnimator(anim: Animate, view: View): Animator {
        val node = this
        val (valueFrom, valueTo) = anim.range.invoke(node)
        return ValueAnimator.ofFloat(valueFrom, valueTo).apply {
            duration = anim.duration

            addListener(object : AnimatorListenerAdapter() {

                override fun onAnimationStart(animation: Animator) {
                    anim.onStart?.invoke(node)
                }

                override fun onAnimationEnd(animation: Animator) {
                    anim.onEnd?.invoke(node)
                }
            })

            addUpdateListener {
                val value = it.animatedValue as Float
                anim.onUpdate?.invoke(node, value)
                view.invalidate()
            }
        }
    }

}