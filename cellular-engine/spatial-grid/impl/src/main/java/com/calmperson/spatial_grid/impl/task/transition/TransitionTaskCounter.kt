package com.calmperson.spatial_grid.impl.task.transition

object TransitionTaskCounter {

    private var counter = 0

    val transition: Int
        get() = counter

    fun increase() {
        counter++
    }

}