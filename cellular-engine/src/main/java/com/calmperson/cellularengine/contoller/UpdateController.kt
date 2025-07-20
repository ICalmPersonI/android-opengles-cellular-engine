package com.calmperson.cellularengine.contoller

import it.unimi.dsi.fastutil.longs.Long2LongMap

public interface UpdateController {
    public fun update(hashes: LongArray)
    public fun getCells(): Long2LongMap
}