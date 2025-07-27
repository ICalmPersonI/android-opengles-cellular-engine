package com.calmperson.cellularengine.rule

import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid

public interface Rule {

    public fun step(
        keys: LongArray,
        start: Int,
        end: Int,
        currentGen: SpatialGrid,
        candidatesBufferIndex: Int
    )

}