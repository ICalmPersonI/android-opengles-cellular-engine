package com.calmperson.simulation.impl.spatial_grid

import com.calmperson.api.gl.fence.Fence
import com.calmperson.simulation.api.spatial_grid.InitialContent
import com.calmperson.simulation.api.spatial_grid.SpatialGrid
import com.calmperson.simulation.impl.spatial_grid.input_buffer.SpatialGridInputBufferImpl
import com.calmperson.triple_buffer.ThreadSafeTripleBuffer
import kotlinx.coroutines.delay
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

internal object InitialContentImpl {

    suspend fun <T: MutableSpatialGrid> InitialContent.apply(
        tripleBuffer: ThreadSafeTripleBuffer<SpatialGrid, T>,
        fenceFactory: () -> Fence
    ) {
        val back = tripleBuffer.back

        val tileSize = back.tileSize
        val width = back.width
        val height = back.height

        val widthInTiles = tileSize.sizeInTiles(width)
        val heightInTiles = tileSize.sizeInTiles(height)
        val capacity = widthInTiles * heightInTiles
        val inputBuffer = SpatialGridInputBufferImpl(tileSize, widthInTiles, heightInTiles, capacity)

        val centerX = width / 2.0
        val centerY = height / 2.0

        when (this) {
            InitialContent.RADIAL_WAVE -> {
                for (x in 0 until width) {
                    for (y in 0 until height) {
                        val shiftedX = x - centerX
                        val shiftedY = y - centerY

                        val r = sqrt((shiftedX * shiftedX + shiftedY * shiftedY))
                        val angle = atan2(shiftedY, shiftedX)

                        val value = sin(r / 20 + cos(angle * 3))
                        if (value > 0.9) {
                            inputBuffer.put(x, y, 1)
                        }
                    }
                }
            }

            InitialContent.RANDOM -> {
                for (x in 0 until width) {
                    for (y in 0 until height) {
                        val value: Byte = Random.nextInt(Byte.MIN_VALUE.toInt(), Byte.MAX_VALUE.toInt()).toByte()
                        inputBuffer.put(x, y, value)
                    }
                }
            }
        }

        back.bind()
        inputBuffer.apply(back)
        val fence = fenceFactory.invoke()
        while (!fence.isComplete()) {
            delay(1)
        }
        fence.destroy()

        tripleBuffer.update()
    }
}