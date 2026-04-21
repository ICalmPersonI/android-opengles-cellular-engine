package com.calmperson.spatial_grid.api

enum class SpatialGridContent {
    RADIAL_WAVE, RANDOM;

    companion object {
        fun findOrNull(value: String): SpatialGridContent? {
            return SpatialGridContent.entries.find { it.toString() == value }
        }

    }
}