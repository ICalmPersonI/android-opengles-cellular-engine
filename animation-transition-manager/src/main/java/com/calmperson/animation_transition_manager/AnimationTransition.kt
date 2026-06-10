package com.calmperson.animation_transition_manager


sealed class Action<T, E>()

class AnimateSequence<T, E>(
    val animators: Array<out Animate<T>>
) : Action<T, E>()
class AnimateParallel<T, E>(
    val animators: Array<out Animate<T>>
) : Action<T, E>()

class Animate<T>(
    val items: List<T>,
    val duration: Long,
    val range: ((T) -> Pair<Float, Float>)? = null,
    val ranges: List<Pair<Float, Float>>? = null,
    val onUpdate: ((T, Float) -> Unit)? = null,
    val onStart: ((T) -> Unit)? = null,
    val onEnd: ((T) -> Unit)? = null,
)
class SnapshotChange<T, E>(
    val snapshot: E?
) : Action<T, E>()



class TransitionSequenceBuilder<T, E> {
    private val actions = mutableListOf<Action<T, E>>()

    fun sequence(block: AnimationsBuilder<T>.() -> Unit) {
        val builder = AnimationsBuilder<T>()
        builder.block()

        actions += AnimateSequence(builder.build())
    }

    fun parallel(block: AnimationsBuilder<T>.() -> Unit) {
        val builder = AnimationsBuilder<T>()
        builder.block()

        actions += AnimateParallel(builder.build())
    }


    fun setSnapshot(snapshot: E?) {
        actions += SnapshotChange(snapshot)
    }

    fun build() = actions.toList()
}

class AnimationsBuilder<T> {

    private val animations = mutableListOf<Animate<T>>()

    fun animate(
        items: List<T>,
        duration: Long = 300L,
        range: (T) -> Pair<Float, Float>,
        onUpdate: ((T, Float) -> Unit)? = null,
        onStart: ((T) -> Unit)? = null,
        onEnd: ((T) -> Unit)? = null,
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
        items: List<T>,
        duration: Long = 300L,
        ranges: List<Pair<Float, Float>>,
        onUpdate: ((T, Float) -> Unit)? = null,
        onStart: ((T) -> Unit)? = null,
        onEnd: ((T) -> Unit)? = null,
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

    fun build(): Array<Animate<T>> = animations.toTypedArray()
}

fun <T, E> buildTransition(block: TransitionSequenceBuilder<T, E>.() -> Unit): List<Action<T, E>> {
    return TransitionSequenceBuilder<T, E>().apply(block).build()
}