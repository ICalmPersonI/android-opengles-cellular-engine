package com.calmperson.spatial_grid.api.processor

import com.calmperson.rule.api.Rule
import com.calmperson.spatial_grid.api.grid.SpatialGrid
import com.calmperson.triple_buffer.TripleBuffer
import java.util.UUID

public interface SimulationProcessor {
    public suspend fun start(id: UUID, tripleBuffer: TripleBuffer<SpatialGrid>, rule: Rule, tileSize: Int)
    public suspend fun isRunning(id: UUID): Boolean
    public suspend fun stop(id: UUID)
    public suspend fun scaleDelay(scaleFactor: Float)
    public fun dispose()
}