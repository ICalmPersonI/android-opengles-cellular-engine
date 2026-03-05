package com.calmperson.directional_slider

enum class Direction {
    VERTICAL, HORIZONTAL;

    companion object {
        fun get(id: Int): Direction {
            return when (id) {
                1 -> VERTICAL
                2 -> HORIZONTAL
                else -> throw IllegalArgumentException()
            }
        }
    }
}