package com.calmperson.cellularengine.rule

import com.calmperson.cellularengine.Constants.CHUNK_SIZE
import com.calmperson.cellularengine.data.spatialgrid.MutableSpatialGrid
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid
import it.unimi.dsi.fastutil.longs.LongOpenHashBigSet

public class RuleBuffer(
    candidatesBufferSize: Int
) {

    private val _nextGenBuffer: MutableSpatialGrid = MutableSpatialGrid(CHUNK_SIZE)
    private val candidatesBuffers = List(candidatesBufferSize + 1) { LongOpenHashBigSet() }

    public val nextGenBuffer: SpatialGrid
        get() = _nextGenBuffer

    //private val mutex = Mutex()
    @Synchronized
    public fun put(x: Int, y: Int, value: Short) {
        _nextGenBuffer.put(x, y, value)
        /*
        mutex.withLock {
            _nextGenBuffer.put(x, y, value)
        }

         */
    }

    public fun getCandidatesBuffer(index: Int): LongOpenHashBigSet {
        return candidatesBuffers[index]
    }

    public fun clear() {
        _nextGenBuffer.clear()
        candidatesBuffers.forEach(LongOpenHashBigSet::clear)
    }

}