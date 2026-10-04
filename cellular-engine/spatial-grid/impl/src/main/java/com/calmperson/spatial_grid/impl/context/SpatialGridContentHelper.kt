package com.calmperson.spatial_grid.impl.context

import com.calmperson.spatial_grid.api.SpatialGridContent
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

internal object SpatialGridContentHelper {

    fun createBuffer(spatialGridContent: SpatialGridContent, size: Int): ByteArray {
        val buffer = ByteArray(size * size)

        val centerX = size/ 2.0
        val centerY = size / 2.0

        when (spatialGridContent) {
            SpatialGridContent.RADIAL_WAVE -> {
                for (x in 0 until size) {
                    for (y in 0 until size) {
                        val shiftedX = x - centerX
                        val shiftedY = y - centerY

                        val r = sqrt((shiftedX * shiftedX + shiftedY * shiftedY))
                        val angle = atan2(shiftedY, shiftedX)

                        val value = sin(r / 20 + cos(angle * 3))
                        if (value > 0.9) {
                            val index = y * size + x
                            buffer[index] = 1
                        }
                    }
                }
            }

            SpatialGridContent.RANDOM -> {
                Random.nextBytes(buffer)
            }

            SpatialGridContent.SQUARE -> {
                val halfSize = size * 0.10 / 2.0
                for (y in 0 until size) {
                    for (x in 0 until size) {

                        val shiftedX = x - centerX
                        val shiftedY = y - centerY

                        if (abs(shiftedX) <= halfSize && abs(shiftedY) <= halfSize) {
                            val index = y * size + x
                            buffer[index] = 1
                        }
                    }
                }
            }

            SpatialGridContent.BINARY_RANDOM -> {
                val flatSize = size * size
                for (i in 0 until flatSize) {
                    buffer[i] = Random.nextInt(2).toByte()
                }
            }
        }

        return buffer
    }
}