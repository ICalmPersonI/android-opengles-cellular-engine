package com.calmperson.api.core.scene

import java.io.File
import java.util.UUID

public interface SimulationBoundsManager : SimulationBoundsProvider {
    public fun create(
        id: UUID,
        centerWorldX: Int, centerWorldY: Int,
        width: Int, height: Int,
    )
    public fun move(id: UUID, worldX: Int, worldY: Int, width: Int = -1, height: Int = -1)
    public fun delete(id: UUID): Boolean
    public suspend fun save(dir: File)
    public suspend fun load(dir: Array<File>)
}