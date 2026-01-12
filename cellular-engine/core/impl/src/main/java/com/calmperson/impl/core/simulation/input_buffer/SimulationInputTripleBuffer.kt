package com.calmperson.impl.core.simulation.input_buffer

import com.calmperson.impl.core.triple_buffer.ThreadSafeTripleBuffer
import java.util.UUID

public class SimulationInputTripleBuffer(
    private val id: UUID,
    factory: () -> MutableSimulationInputBuffer
) : ThreadSafeTripleBuffer<SimulationInputBuffer, MutableSimulationInputBuffer>() {

    override var active: MutableSimulationInputBuffer = factory()
    override var pending: MutableSimulationInputBuffer = factory()
    override val back: MutableSimulationInputBuffer = factory()

    public fun clear() {
        pending.clear()
        back.clear()
        hasChanged.set(true)
    }

    override suspend fun _update() {
        update()
    }

    override fun update() {
        pending.merge(back)
        hasChanged.set(true)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SimulationInputTripleBuffer) return false
        return id == other.id
    }

    override fun hashCode(): Int {
        return id.hashCode()
    }

    public fun dispose() {
        this.active.dispose()
        this.pending.dispose()
        this.back.dispose()
    }

}