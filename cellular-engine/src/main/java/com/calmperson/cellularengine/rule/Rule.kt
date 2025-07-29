package com.calmperson.cellularengine.rule

import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid
import it.unimi.dsi.fastutil.longs.LongOpenHashBigSet

public interface Rule {

    public fun step(
        currentGen: SpatialGrid,
        candidates: LongOpenHashBigSet
    )

}