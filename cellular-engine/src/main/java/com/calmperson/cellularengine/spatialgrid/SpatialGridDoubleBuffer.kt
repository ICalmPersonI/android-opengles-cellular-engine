package com.calmperson.cellularengine.spatialgrid

import com.calmperson.cellularengine.celldataholder.CellData
import com.calmperson.cellularengine.doublebuffer.DoubleBuffer
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap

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

    override fun update(cells: Long2ObjectOpenHashMap<CellData?>) {
        _next.clear()
        for ((hash, data) in cells) {
            if (hash == Long.MAX_VALUE || data == null) continue
            val x = SpatialHash.unpackX(hash)
            val y = SpatialHash.unpackY(hash)
            _next.put(x, y)
        }
        swap()
    }

}