package com.calmperson.simulation.impl.statistic_broadcast

import com.calmperson.simulation.api.statistic_broadcast.SimulationStatisticBroadcast
import com.calmperson.simulation.impl.cell_state.CellStateRegistryImpl
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

public class SimulationStatisticBroadcastImpl : SimulationStatisticBroadcast {

    private class Subscriber(
        val update: (genNumber: Int, currentGenDuration: Int, averageGenDuration: Float, stateCount: IntArray) -> Unit,
        val stateCount: IntArray = IntArray(CellStateRegistryImpl.CELL_STATES_NUMBER)
    )

    private val subscribes = ConcurrentHashMap<UUID, Subscriber>()

    private var genNumber: Int = 0
    private var averageGenDuration: Float = 0f

    public override fun update(genDuration: Int, stateCountArray: IntArray?) {
        if (genDuration != 0) {
            this.genNumber++
        }
        this.averageGenDuration = ((averageGenDuration * (genNumber - 1)) + genDuration) / genNumber
        for (sub in subscribes.values) {
            val stateCount = sub.stateCount
            stateCountArray?.let { arr ->
                System.arraycopy(stateCountArray, 0, stateCount, 0,
                    CellStateRegistryImpl.CELL_STATES_NUMBER
                )
            }
            sub.update(genNumber, genDuration, averageGenDuration, stateCount)
        }
    }

    public override fun subscribe(update: (Int, Int, Float, IntArray) -> Unit): UUID {
        val id = UUID.randomUUID()
        subscribes.put(id, Subscriber(update))
        return id
    }

    private fun unsubscribe(id: UUID) {
        subscribes.remove(id)
    }

    public fun dispose() {
        subscribes.clear()
    }

}