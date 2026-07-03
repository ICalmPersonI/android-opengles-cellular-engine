package com.calmperson.rule_registry.rule_view.animation_transition

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ValueAnimator
import android.view.View
import androidx.core.animation.addListener
import com.calmperson.rule_registry.rule_view.RuleView
import com.calmperson.rule_registry.rule_view.tree.RuleTree
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode

internal class AnimationTransitionExecutor(private val view: RuleView) {

    private var animatorSet: AnimatorSet? = null

    private var _snapshot: RuleTree? = null
    val snapshot: RuleTree?
        get() = _snapshot

    fun execute(
        actions: List<Action>,
        onStart: () -> Unit = { },
        onEnd: () -> Unit = { }
    ) {
        animatorSet?.removeAllListeners()
        animatorSet?.cancel()
        _snapshot = null
        view.invalidate()

        val animatorSequence = mutableListOf<Animator>()

        for (action in actions) {
            when (action) {

                is AnimateSequence -> {
                    if (action.animators.isEmpty()) continue

                    for (anim in action.animators) {
                        val animators = mutableListOf<Animator>()
                        for (i in anim.items.indices) {
                            val item = anim.items[i]
                            animators += item.createAnimator(i, anim, view)
                        }

                        animatorSequence += AnimatorSet().apply {
                            playTogether(animators)
                        }
                    }
                }

                is AnimateParallel -> {
                    if (action.animators.isEmpty()) continue

                    val animators = mutableListOf<Animator>()
                    for (anim in action.animators) {
                        for (i in anim.items.indices) {
                            val item = anim.items[i]
                            animators += item.createAnimator(i, anim, view)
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

            }

        }

        animatorSet = AnimatorSet().apply {
            playSequentially(animatorSequence)
            addListener(
                onStart = { onStart.invoke() },
                onEnd = {
                    onEnd.invoke()
                    _snapshot = null
                    view.invalidate()
                }
            )
            start()
        }
    }

    fun cancelAll() {
        animatorSet?.removeAllListeners()
        animatorSet?.cancel()
        _snapshot = null
    }


    private fun RuleTreeNode.createAnimator(index: Int, anim: Animate, view: View): Animator {
        val node = this
        val (valueFrom, valueTo) = anim.range?.invoke(node)
            ?: anim.ranges?.get(index)
            ?: throw IllegalStateException(
                "Unable to resolve animation range. Neither a range function nor a ranges list is provided."
            )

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