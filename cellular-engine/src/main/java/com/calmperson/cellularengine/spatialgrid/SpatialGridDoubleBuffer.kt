package com.calmperson.cellularengine.spatialgrid

import com.calmperson.cellularengine.doublebuffer.DoubleBuffer

class SpatialGridDoubleBuffer(chunkSize: Int) : DoubleBuffer<MutableSpatialGrid>() {

    @Volatile override var _current: MutableSpatialGrid = MutableSpatialGrid(chunkSize)
    override var _next: MutableSpatialGrid = MutableSpatialGrid(chunkSize)

    override fun update(hashes: LongArray) {
        _next.clear()
        for (hash in hashes) {
            if (hash == Long.MAX_VALUE) continue
            val x = SpatialHash.unpackX(hash)
            val y = SpatialHash.unpackY(hash)
            _next.put(x, y)
        }
        swap()
    }

}