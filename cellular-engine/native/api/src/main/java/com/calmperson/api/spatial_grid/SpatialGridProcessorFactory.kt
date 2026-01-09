package com.calmperson.api

import com.calmperson.api.spatial_grid.SpatialGridProcessor
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import java.util.concurrent.ExecutorService

interface SpatialGridProcessorFactory {
    fun create(
        scope: CoroutineScope,
        dispatcher: CoroutineDispatcher,
        executor: ExecutorService,
        job: Job
    ): SpatialGridProcessor
}