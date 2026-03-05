package com.calmperson.reveal_layout

enum class Orientation {
    LEFT, TOP, RIGHT, BOTTOM;

    companion object {
        fun get(id: Int): Orientation {
            return when (id) {
                1 -> LEFT
                2 -> TOP
                3 -> RIGHT
                4 -> BOTTOM
                else -> throw IllegalArgumentException()
            }
        }
    }
}