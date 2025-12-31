package com.calmperson.api

import com.calmperson.api.spatialgrid.SpatialGridProcessor

interface SpatialGridProcessorFactory {
    fun create(): SpatialGridProcessor
}