package com.calmperson.simulation.impl.statistics

import com.calmperson.simulation.api.statistics.SimulationStatisticsBroadcast
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

internal class SimulationStatisticsBroadcastImpl : SimulationStatisticsBroadcast {

    private class Subscriber(
        val update: (genNumber: Int, lastGenDuration: Int, averageGenDuration: Float) -> Unit,
    )

    private val subscribes = ConcurrentHashMap<UUID, Subscriber>()

    internal fun update(statistics: SimulationStatistics) {
        for (sub in subscribes.values) {
            sub.update(statistics.genNumber, statistics.lastGenDuration, statistics.averageGenDuration)
        }
    }

    override fun subscribe(update: (Int, Int, Float) -> Unit): UUID {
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