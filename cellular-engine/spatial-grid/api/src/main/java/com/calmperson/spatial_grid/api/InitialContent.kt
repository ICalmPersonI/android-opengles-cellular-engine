package com.calmperson.spatial_grid.api

enum class InitialContent {
    RADIAL_WAVE, RANDOM;

    companion object {
        fun findOrNull(value: String): InitialContent? {
            return InitialContent.entries.find { it.toString() == value }
        }

    }
}