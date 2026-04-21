package com.calmperson.spatial_grid.impl.instance

import com.calmperson.spatial_grid.api.SpatialGridContent
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

internal object SpatialGridContentHelper {

    fun createBuffer(spatialGridContent: SpatialGridContent, width: Int, height: Int): ByteArray {
        val buffer = ByteArray(width * height)

        val centerX = width / 2.0
        val centerY = height / 2.0

        when (spatialGridContent) {
            SpatialGridContent.RADIAL_WAVE -> {
                for (x in 0 until width) {
                    for (y in 0 until height) {
                        val shiftedX = x - centerX
                        val shiftedY = y - centerY

                        val r = sqrt((shiftedX * shiftedX + shiftedY * shiftedY))
                        val angle = atan2(shiftedY, shiftedX)

                        val value = sin(r / 20 + cos(angle * 3))
                        if (value > 0.9) {
                            val index = y * width + x
                            buffer[index] = 1
                        }
                    }
                }
            }

            SpatialGridContent.RANDOM -> {
                Random.nextBytes(buffer)
            }
        }

        return buffer
    }
}