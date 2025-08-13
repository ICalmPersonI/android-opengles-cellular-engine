package com.calmperson.cellularengine.domain.spatialgrid

import com.calmperson.cellularengine.doublebuffer.DoubleBuffer
import java.util.concurrent.atomic.AtomicReference

public class SpatialGridDoubleBuffer(
    gridWidth: Int, gridHeigh:Int, chunkSize: Int
) : DoubleBuffer<MutableSpatialGrid>() {

    override val _active: AtomicReference<MutableSpatialGrid> = AtomicReference(MutableSpatialGrid(gridWidth, gridHeigh, chunkSize))
    override var next: MutableSpatialGrid = MutableSpatialGrid(gridWidth, gridHeigh, chunkSize)

    override fun getActive(): MutableSpatialGrid {
        return _active.get()
    }

}