package com.calmperson.cellularengine.spatialgrid

internal object SpatialHash {

    fun packCoordinates(x: Int, y: Int): Long {
        if (x >= Int.MAX_VALUE || y >= Int.MAX_VALUE || x <= Int.MIN_VALUE || y <= Int.MIN_VALUE) {
            throw IllegalArgumentException("Out of bounds.")
        }
        return (x.toLong() shl 32) or (y.toLong() and 0xFFFFFFFFL)
    }

    fun unpackX(hash: Long): Int {
        return (hash shr 32).toInt()
    }

    fun unpackY(hash: Long): Int {
        return (hash and 0xFFFFFFFFL).toInt()
    }

}