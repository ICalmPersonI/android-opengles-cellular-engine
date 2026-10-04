package com.calmperson.spatial_grid.impl.processor.task.compute

object ComputeTaskFrameCounter {

    private var counter = 0

    val frame: Int
        get() = counter

    fun increase() {
        counter++
    }

}