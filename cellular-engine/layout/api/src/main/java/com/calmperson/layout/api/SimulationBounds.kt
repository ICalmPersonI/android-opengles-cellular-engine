package com.calmperson.layout.api

import java.util.UUID

public interface SimulationBounds : Rectangle {
    public val simulationId: UUID
}