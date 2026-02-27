package com.calmperson.simulation.impl.statistics

import com.calmperson.simulation.api.simulation.statistics.SimulationStatisticsBroadcast
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

internal class SimulationStatisticBroadcastImpl : SimulationStatisticsBroadcast {

    private class Subscriber(
        val update: (genNumber: Int, lastGenDuration: Int, averageGenDuration: Float, stateCount: List<Int>) -> Unit,
    )

    private val subscribes = ConcurrentHashMap<UUID, Subscriber>()

    internal fun update(genNumber: Int, lastGenDuration: Int, averageGenDuration: Float, stateCount: List<Int>) {
        for (sub in subscribes.values) {
            sub.update(genNumber, lastGenDuration, averageGenDuration, stateCount)
        }
    }

    override fun subscribe(update: (Int, Int, Float, List<Int>) -> Unit): UUID {
        val id = UUID.randomUUID()
        subscribes[id] = Subscriber(update)
        return id
    }

    override fun unsubscribe(id: UUID) {
        subscribes.remove(id)
    }

    override fun dispose() {
        subscribes.clear()
    }

}