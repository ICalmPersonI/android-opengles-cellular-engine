package com.calmperson.cellularengine.data.spatialgrid

import com.calmperson.cellularengine.Constants.CHUNK_SIZE
import com.calmperson.cellularengine.Constants.SPATIAL_GRID_SIZE
import com.calmperson.cellularengine.doublebuffer.DoubleBuffer
import java.util.concurrent.atomic.AtomicReference

public class SpatialGridDoubleBuffer : DoubleBuffer<MutableSpatialGrid>() {

    override val _active: AtomicReference<MutableSpatialGrid> = AtomicReference(MutableSpatialGrid(SPATIAL_GRID_SIZE, CHUNK_SIZE))
    override var next: MutableSpatialGrid = MutableSpatialGrid(SPATIAL_GRID_SIZE, CHUNK_SIZE)

    override fun getActive(): MutableSpatialGrid {
        return _active.get()
    }

}