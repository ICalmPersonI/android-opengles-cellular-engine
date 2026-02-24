package com.calmperson.spatial_grid.impl.utils

internal object Utils {
    fun readResourceFile(path: String): String {
        val resource = object {}.javaClass.getResource(path)
            ?: throw IllegalArgumentException("Resource not found: $path")
        return resource.readText()
    }

}