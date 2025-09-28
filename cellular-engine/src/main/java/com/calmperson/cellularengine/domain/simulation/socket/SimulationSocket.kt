package com.calmperson.cellularengine.domain.simulation.socket

public class SimulationSocket(
    simulationId: Short,
    socketSide: SimulationSocketSide,
    outSocketBufferSize: Int
) {
    public val inSocket: SimulationInSocket = SimulationInSocket()
    public val outSocket: SimulationOutSocket = SimulationOutSocket(simulationId, socketSide, outSocketBufferSize)

    public var connectedWithId: Short? = null
    public var connectedWithSide: SimulationSocketSide? = null
}