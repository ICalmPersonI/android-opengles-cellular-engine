package com.calmperson.spatial_grid.impl.grid

import com.calmperson.api.gl.allocator.GlObjectAllocator
import java.nio.ByteBuffer

public class MutableSpatialGrid(
    width: Int, height: Int,
    glObjectAllocator: GlObjectAllocator
) : SpatialGrid(
    width, height,
    glObjectAllocator
) {

    public suspend fun put(xOffset: Int, yOffset: Int, width: Int, height: Int, buffer: ByteBuffer): Unit  {
        texture.write(xOffset, yOffset, width, height, buffer)
    }

    public suspend fun put(x: Int, y: Int, value: Byte): Unit {
        texture.write(x, y, value)
    }

    public fun swap(with: MutableSpatialGrid): Unit {
        val temp = super.texture
        super.texture = with.texture
        with.texture = temp
    }

}