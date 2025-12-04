package com.calmperson.api.cellstate


public interface Color {
    public val a: Float
    public val r: Float
    public val g: Float
    public val b: Float

    public fun cpy(): Color
}