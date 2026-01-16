package com.calmperson.spatial_grid.impl.grid

import com.calmperson.api.gl.executor.OffRenderGlContextExecutor
import com.calmperson.api.gl.texture.Texture
import com.calmperson.spatial_grid.api.grid.InitialContent
import com.calmperson.spatial_grid.api.grid.SpatialGridTripleBufferFactory
import com.calmperson.spatial_grid.impl.grid.InitialContentImpl.apply

class SpatialGridTripleBufferFactoryImpl(
    private val glContextExecutor: OffRenderGlContextExecutor,
    private val textureFactory: suspend (Int, Int) -> Texture
) : SpatialGridTripleBufferFactory {
    override fun create(
        widthInChunks: Int,
        heightInChunks: Int,
        initialContent: InitialContent,
    ): SpatialGridTripleBuffer {
        val tripleBuffer = SpatialGridTripleBuffer {
            MutableSpatialGrid(
                widthInChunks, heightInChunks,
                glContextExecutor,
                textureFactory
            )
        }
        glContextExecutor.runBlocking {
            initialContent.apply(tripleBuffer)
        }
        return tripleBuffer
    }
}