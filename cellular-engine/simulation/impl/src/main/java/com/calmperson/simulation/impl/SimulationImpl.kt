package com.calmperson.simulation.impl

import com.calmperson.simulation.api.grid.SpatialGrid
import com.calmperson.simulation.api.rule.Rule
import com.calmperson.simulation.api.simulation.Simulation
import com.calmperson.simulation.impl.cell_state.CellStateRegistryImpl
import com.calmperson.simulation.impl.input_buffer.MutableSimulationInputBuffer
import com.calmperson.simulation.impl.input_buffer.SimulationInputTripleBuffer
import com.calmperson.triple_buffer.TripleBuffer
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.ExperimentalCoroutinesApi
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean

public class SimulationImpl : Simulation {

    public companion object {
        private val TAG = SimulationImpl::class.simpleName
    }

    public override val id: UUID
    public override val spatialGridTripleBuffer: TripleBuffer<SpatialGrid>
    //public override val inputBufferTripleBuffer: SimulationInputTripleBuffer
    public override val cellStateRegistry: CellStateRegistryImpl

    private var _rule: Rule
    public override val rule: Rule
        get() = _rule
    private val isRunning = AtomicBoolean(false)

    private val statisticsBroadcast: SimulationStatisticsBroadcast

    @OptIn(DelicateCoroutinesApi::class, ExperimentalCoroutinesApi::class)
    public constructor(
        id: UUID,
        width: Int, height: Int,
        rule: Rule,
        spatialGridTripleBuffer: TripleBuffer<SpatialGrid>,
    ) {
        this.id = id

        this.spatialGridTripleBuffer = spatialGridTripleBuffer
        /*
        this.inputBufferTripleBuffer = SimulationInputTripleBuffer(id) {
            MutableSimulationInputBuffer(width, height)
        }

         */
        this.cellStateRegistry = CellStateRegistryImpl()

        this._rule = rule
        this.statisticsBroadcast = SimulationStatisticsBroadcast()
    }

    public override fun scaleUpdateRate(scaleFactor: Int) {

    }

    public override fun collectStatistics(update: (Int, Int, Float, IntArray) -> Unit): UUID {
        return statisticsBroadcast.subscribe(update)
    }

    public override fun isRunning(): Boolean {
        return isRunning.get()
    }

    public override fun putCells(centerX: Int, centerY: Int, cellState: Byte, radius: Int): Boolean {
        if (isRunning()) return false

        //val back = inputBufferTripleBuffer.back

        val startY = centerY - radius
        val startX = centerX - radius
        val endY = centerY + radius
        val endX = centerX + radius

        var y = startY
        while (y <= endY) {
            var x = startX
            while (x <= endX) {
                //back.put(x, y,cellState)
                x++
            }
            y++
        }

        //inputBufferTripleBuffer.update()
        return true
    }

    public override fun releaseInputBuffer() {
        /*
        if (inputBufferTripleBuffer.back.isEmpty()) return

        spatialGridTripleBuffer.back.replaceWith(spatialGridTripleBuffer.getActiveBuffer())

        inputBufferTripleBuffer.getActiveBuffer().release(spatialGridTripleBuffer.back)
        spatialGridTripleBuffer.update()

        inputBufferTripleBuffer.clear()

         */
    }

    public override fun dispose() {
        //inputBufferTripleBuffer.dispose()
        spatialGridTripleBuffer.dispose()
        System.gc()
    }

}
