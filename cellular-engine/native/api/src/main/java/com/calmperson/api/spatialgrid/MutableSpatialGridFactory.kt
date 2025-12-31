package com.calmperson.api

interface MutableSpatialGridFactory {
    fun create(widthInChunks: Int, heightInChunks: Int): MutableSpatialGrid
}