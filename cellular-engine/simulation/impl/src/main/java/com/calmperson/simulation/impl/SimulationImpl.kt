package com.calmperson.simulation.impl

import com.calmperson.simulation.api.spatial_grid.SpatialGrid
import com.calmperson.simulation.api.rule.Rule
import com.calmperson.simulation.api.simulation.Simulation
import com.calmperson.simulation.api.spatial_grid.input_buffer.SpatialGridInputBuffer
import com.calmperson.simulation.api.statistic_broadcast.SimulationStatisticBroadcast
import com.calmperson.simulation.impl.cell_state.CellStateRegistryImpl
import com.calmperson.simulation.impl.spatial_grid.input_buffer.SpatialGridInputBufferImpl
import com.calmperson.simulation.impl.spatial_grid.SpatialGridImpl
import com.calmperson.triple_buffer.ThreadSafeTripleBuffer
import kotlinx.coroutines.runBlocking
import java.util.UUID

public class SimulationImpl(
    override val id: UUID,
    override val spatialGridTripleBuffer: ThreadSafeTripleBuffer<SpatialGrid, SpatialGridImpl>,
    override val spatialGridInputTripleBuffer: ThreadSafeTripleBuffer<SpatialGridInputBuffer, SpatialGridInputBufferImpl>,
    override val cellStateRegistry: CellStateRegistryImpl,
    override val statisticBroadcast: SimulationStatisticBroadcast,
    private var _rule: Rule,
) : Simulation {

    public companion object {
        private val TAG = SimulationImpl::class.simpleName
    }

    public override val rule: Rule
        get() = _rule


    public override fun putCells(centerX: Int, centerY: Int, cellState: Byte, radius: Int): Boolean {
        val back = spatialGridInputTripleBuffer.back

        val startY = centerY - radius
        val startX = centerX - radius
        val endY = centerY + radius
        val endX = centerX + radius

        var y = startY
        while (y <= endY) {
            var x = startX
            while (x <= endX) {
                back.put(x, y,cellState)
                x++
            }
            y++
        }

        runBlocking { spatialGridInputTripleBuffer.update() }
        return true
    }

    public override fun dispose() {
        spatialGridInputTripleBuffer.dispose()
        spatialGridTripleBuffer.dispose()
        System.gc()
    }

}
