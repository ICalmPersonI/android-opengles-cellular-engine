package com.calmperson.api.simulation

public interface SimulationBoundsManager : SimulationBoundsProvider {
    public fun create(
        id: Short,
        centerWorldX: Int, centerWorldY: Int,
        width: Int, height: Int,
    )
    public fun move(id: Short, worldX: Int, worldY: Int, width: Int = -1, height: Int = -1)
    public fun delete(id: Short): Boolean
}