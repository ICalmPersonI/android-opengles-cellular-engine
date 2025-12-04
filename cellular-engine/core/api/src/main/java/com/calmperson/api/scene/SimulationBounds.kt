package com.calmperson.api.scene

import java.util.UUID

public interface SimulationBounds : Rectangle {
    public val simulationId: UUID
}