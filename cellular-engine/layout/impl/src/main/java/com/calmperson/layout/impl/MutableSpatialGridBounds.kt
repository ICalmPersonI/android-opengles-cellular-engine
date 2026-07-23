package com.calmperson.layout.impl

import com.calmperson.layout.api.SpatialGridBounds

internal class MutableSpatialGridBounds : SpatialGridBounds {

    override val id: Long

    override val centerX: Int
        get() = _centerX
    override val centerY: Int
        get() = _centerY


    override val minX: Int
        get() = _minX
    override val minY: Int
        get() = _minY
    override val maxX: Int
        get() = _maxX
    override val maxY: Int
        get() = _maxY

    override val width: Int
        get() = _width
    override val height: Int
        get() = _height


    private var _centerX: Int = 0
    private var _centerY: Int = 0


    private var _minX: Int = 0
    private var _minY: Int = 0
    private var _maxX: Int = 0
    private var _maxY: Int = 0

    private var _width: Int = 0
    private var _height: Int = 0

    constructor(
        id: Long,
        minX: Int, minY: Int, maxX: Int, maxY: Int
    ) {
        this.id = id
        update(minX, minY, maxX, maxY)
    }

    companion object {

        fun of(
            id: Long, x: Int, y: Int, width: Int, height: Int
        ): MutableSpatialGridBounds {

            val minX = x - (width / 2)
            val minY = y - (height / 2)
            val maxX = minX + width - 1
            val maxY = minY + height - 1

            return MutableSpatialGridBounds(id, minX, minY, maxX, maxY)
        }

        fun ofRawBounds(
            id: Long, minX: Int, minY: Int, maxX: Int, maxY: Int
        ): MutableSpatialGridBounds {
            return MutableSpatialGridBounds(id, minX, minY, maxX, maxY)
        }

        fun of(bounds: SpatialGridBounds): MutableSpatialGridBounds {
            return MutableSpatialGridBounds(bounds.id, bounds.minX, bounds.minY, bounds.maxX, bounds.maxY)
        }
    }

    fun update(minX: Int, minY: Int, maxX: Int, maxY: Int) {
        this._centerX = (minX + maxX) / 2
        this._centerY = (minY + maxY) / 2

        this._minX = minX
        this._minY = minY
        this._maxX = maxX
        this._maxY = maxY

        this._width = maxX - minX + 1
        this._height = maxY - minY + 1
    }

    fun moveTo(x: Int, y: Int, width: Int, height: Int) {

        val minX = x - (width / 2)
        val minY = y - (height / 2)
        val maxX = minX + width - 1
        val maxY = minY + height - 1

        update(minX, minY, maxX, maxY)
    }

    fun isCongruent(other: SpatialGridBounds): Boolean {
        return minX == other.minX && minY == other.minY && maxX == other.maxX && maxY == other.maxY
    }

    override fun copy(): SpatialGridBounds {
        return MutableSpatialGridBounds(id, minX, minY, maxX, maxY)
    }

    override fun toString(): String {
        return "SpatialGridBounds(" +
                "id=$id," +
                " centerChunkX=${centerX}, centerChunkY=${centerY}," +
                " min_x=${minX}, min_y=${minY}, max_x=${maxX}, max_y=${maxY}," +
                " width=${width}, height=${height}" +
                ")"
    }



}