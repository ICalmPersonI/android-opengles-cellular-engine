package com.calmperson.cellularengine.domain.simulation.socket


public class SimulationInSocket() {

    private var outSocket: SimulationOutSocket? = null

    public fun connect(outSocket: SimulationOutSocket) {
        this.outSocket = outSocket
    }

    public fun isConnected(): Boolean {
        return outSocket != null
    }

    public fun disconnect() {
        outSocket = null
    }


}