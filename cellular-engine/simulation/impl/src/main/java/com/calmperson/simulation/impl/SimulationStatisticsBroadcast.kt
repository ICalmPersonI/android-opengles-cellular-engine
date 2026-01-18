package com.calmperson.simulation.impl

import com.calmperson.simulation.impl.cell_state.CellStateRegistryImpl.CELL_STATES_NUMBER
import java.nio.ByteBuffer
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

public class SimulationStatisticsBroadcast {

    private class Subscriber(
        val update: (genNumber: Int, currentGenDuration: Int, averageGenDuration: Float, stateCount: IntArray) -> Unit,
        val stateCount: IntArray = IntArray(CELL_STATES_NUMBER)
    )

    private val subscribes = ConcurrentHashMap<UUID, Subscriber>()

    private var genNumber: Int = 0
    private var averageGenDuration: Float = 0f

    public fun update(genDuration: Int, stateCountBuffer: ByteBuffer) {
        val intBuffer = stateCountBuffer.asIntBuffer()

        this.genNumber++
        this.averageGenDuration = ((averageGenDuration * (genNumber - 1)) + genDuration) / genNumber
        for (sub in subscribes.values) {
            val stateCount = sub.stateCount
            intBuffer.get(stateCount)
            sub.update(genNumber, genDuration, averageGenDuration, stateCount)
        }
    }

    public fun subscribe(update: (Int, Int, Float, IntArray) -> Unit): UUID {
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