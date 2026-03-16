package com.calmperson.simulation.impl.statistics

import com.calmperson.simulation.api.statistics.SimulationStatisticsBroadcast
import java.lang.ref.WeakReference
import java.util.concurrent.atomic.AtomicReference

internal class SimulationStatisticsBroadcastImpl : SimulationStatisticsBroadcast {

    private class Subscriber(
        val update: (genNumber: Int, lastGenDuration: Int, averageGenDuration: Float, generationsPerSecond: Int) -> Unit,
    )

    private val subscriber = AtomicReference<WeakReference<Subscriber>>(null)

    private var genNumber = 0
    private var lastGenDuration = 0
    private var averageGenDuration = 0f
    private var generationsPerSecond = 0

    internal fun update(statistics: SimulationStatistics) {
        this.genNumber = statistics.genNumber
        this.lastGenDuration = statistics.lastGenDuration
        this.averageGenDuration = statistics.averageGenDuration
        this.generationsPerSecond = statistics.generationsPerSecond
        subscriber.get()?.get()?.update(
            genNumber,
            lastGenDuration,
            averageGenDuration,
            generationsPerSecond
        )
    }

    override fun subscribe(update: (Int, Int, Float, Int) -> Unit) {
        subscriber.set(WeakReference(Subscriber(update)))
        subscriber.get()?.get()?.update(
            genNumber,
            lastGenDuration,
            averageGenDuration,
            generationsPerSecond
        )
    }

    override fun unsubscribe() {
        subscriber.set(null)
    }

}