package com.calmperson.rule_registry.rule_view.animation_transition

@JvmInline
internal value class AnimationRange(val packed: Long) {

    companion object {
        infix fun Float.to(that: Float): AnimationRange = AnimationRange(this, that)
    }

    constructor(start: Float, end: Float) : this(
        (java.lang.Float.floatToIntBits(start).toLong() shl 32) or
                (java.lang.Float.floatToIntBits(end).toLong() and 0xFFFFFFFFL)
    )

    val start: Float
        get() = java.lang.Float.intBitsToFloat((packed ushr 32).toInt())

    val end: Float
        get() = java.lang. Float.intBitsToFloat(packed.toInt())
}