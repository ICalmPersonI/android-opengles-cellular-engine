package com.calmperson.api.core.scene

import java.util.UUID

public interface SimulationBounds : Rectangle {
    public val simulationId: UUID
}