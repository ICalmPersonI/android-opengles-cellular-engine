package com.calmperson.simulation.statistics_broadcast.impl

import com.calmperson.simulation.statistics_broadcast.api.SimulationStatisticsBroadcast
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

internal class SimulationStatisticBroadcastImpl(
    private val cellColorsNumber: Int
) : SimulationStatisticsBroadcast {

    private inner class Subscriber(
        val update: (genNumber: Int, currentGenDuration: Int, averageGenDuration: Float, stateCount: IntArray) -> Unit,
        val stateCount: IntArray = IntArray(cellColorsNumber)
    )

    private val subscribes = ConcurrentHashMap<UUID, Subscriber>()

    private var genNumber: Int = 0
    private var averageGenDuration: Float = 0f

    override fun update(genDuration: Int, cellIdCountArray: IntArray?) {
        if (genDuration != 0) {
            this.genNumber++
        }
        this.averageGenDuration = ((averageGenDuration * (genNumber - 1)) + genDuration) / genNumber
        for (sub in subscribes.values) {
            val stateCount = sub.stateCount
            cellIdCountArray?.let { arr ->
                System.arraycopy(arr, 0, stateCount, 0, cellColorsNumber)
            }
            sub.update(genNumber, genDuration, averageGenDuration, stateCount)
        }
    }

    override fun subscribe(update: (Int, Int, Float, IntArray) -> Unit): UUID {
        val id = UUID.randomUUID()
        subscribes[id] = Subscriber(update)
        return id
    }

    private fun unsubscribe(id: UUID) {
        subscribes.remove(id)
    }

    fun dispose() {
        subscribes.clear()
    }

}