package com.calmperson.animation_transition_manager

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ValueAnimator
import android.view.View
import androidx.core.animation.addListener

class AnimationTransitionExecutor<E, T>(private val view: View) {

    private var animatorSet: AnimatorSet? = null

    private var _snapshot: E? = null
    val snapshot: E?
        get() = _snapshot

    fun execute(actions: List<Action<T, E>>) {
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
                        for (item in anim.items) {
                            animators += item.createAnimator(anim, view)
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
                        for (item in anim.items) {
                            animators += item.createAnimator(anim, view)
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
            addListener(onEnd = { _snapshot = null; view.invalidate() })
            start()
        }
    }

    fun cancelAll() {
        animatorSet?.removeAllListeners()
        animatorSet?.cancel()
        _snapshot = null
    }


    private fun T.createAnimator(anim: Animate<T>, view: View): Animator {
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