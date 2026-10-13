package com.calmperson.spatial_grid.impl.task.transition

object TransitionTaskFrameCounter {

    private var counter = 0

    val frame: Int
        get() = counter

    fun increase() {
        counter++
    }

}