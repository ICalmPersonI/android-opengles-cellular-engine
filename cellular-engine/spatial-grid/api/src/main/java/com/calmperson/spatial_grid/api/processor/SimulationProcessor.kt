package com.calmperson.spatial_grid.api.processor

import com.calmperson.rule.api.Rule
import com.calmperson.spatial_grid.api.grid.SpatialGrid
import com.calmperson.triple_buffer.TripleBuffer
import java.util.UUID

public interface SimulationProcessor {
    public fun start(id: UUID, tripleBuffer: TripleBuffer<SpatialGrid>, rule: Rule)
    public fun isRunning(id: UUID): Boolean
    public fun stop(id: UUID)
    public fun dispose()
}