package com.calmperson.simulation.impl.spatial_grid

import com.calmperson.simulation.api.spatial_grid.InitialContent
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

object InitialContentImpl {

    suspend fun InitialContent.apply(tripleBuffer: SpatialGridTripleBuffer) {
        val back = tripleBuffer.back

        val width = tripleBuffer.back.width
        val height = tripleBuffer.back.height

        val centerX = width / 2.0
        val centerY = height / 2.0

        back.bind()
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
                            back.put(x, y, 1)
                        }
                    }
                }
            }

            InitialContent.RANDOM -> {
                for (x in 0 until width) {
                    for (y in 0 until height) {
                        val value: Byte = Random.nextInt(Byte.MIN_VALUE.toInt(), Byte.MAX_VALUE.toInt()).toByte()
                        back.put(x, y, value)
                    }
                }
            }
        }

        tripleBuffer.update()
    }
}