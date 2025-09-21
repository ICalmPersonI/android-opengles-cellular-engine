package com.calmperson.cellularengine.domain.simulation.socket


public class SimulationInSocket() {

    private var outSocket: SimulationOutSocket? = null

    public fun connect(outSocket: SimulationOutSocket): Boolean {
        if (outSocket.isLock()) return false
        this.outSocket = outSocket
        this.outSocket?.lock()
        return true
    }

    public fun getConnectedSimulationId(): Short {
        return outSocket?.simulationId ?: -1
    }

    public fun disconnect() {
        this.outSocket?.unlock()
        outSocket = null
    }


}