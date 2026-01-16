package com.calmperson.spatial_grid.impl.grid

import com.calmperson.api.gl.executor.OffRenderGlContextExecutor
import com.calmperson.api.gl.texture.Texture
import com.calmperson.spatial_grid.api.grid.SpatialGrid
import kotlinx.coroutines.withContext
import java.nio.ByteBuffer

public class MutableSpatialGrid : SpatialGrid {


    constructor(
        widthInChunks: Int, heightInChunks: Int,
        glContextExecutor: OffRenderGlContextExecutor,
        textureFactory: suspend (Int, Int) -> Texture
    ) : super(
        widthInChunks, heightInChunks,
        glContextExecutor, textureFactory
    )

    public suspend fun put(xOffset: Int, yOffset: Int, width: Int, height: Int, buffer: ByteBuffer): Unit = withContext(glContextExecutor.dispatcher) {
        texture.write(xOffset, yOffset, width, height, buffer)
    }

    public suspend fun put(x: Int, y: Int, value: Byte): Unit = withContext(glContextExecutor.dispatcher) {
        texture.write(x, y, value)
    }

    public fun swap(with: MutableSpatialGrid): Unit {
        val temp = super.texture
        super.texture = with.texture
        with.texture = temp
    }

}