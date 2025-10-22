package com.calmperson.cellularengine.domain.simulation


import com.badlogic.gdx.Gdx
import com.calmperson.cellularengine.domain.cellstate.CellStateTransitionTable
import com.calmperson.cellularengine.domain.scene.aabbtree.DynamicAABBTree
import com.calmperson.cellularengine.domain.scene.aabbtree.AABBTree
import com.calmperson.cellularengine.domain.scene.simulation.bounds.SimulationBoundsManager
import com.calmperson.cellularengine.domain.scene.simulation.connection.SimulationConnectionManager
import com.calmperson.cellularengine.domain.simulation.socket.SimulationSocketSide
import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer
import kotlinx.coroutines.CoroutineScope


public class SimulationManager(
    private val simulationRepository: SimulationRepository,
    private val simulationBoundsManager: SimulationBoundsManager,
    private val simulationConnectionManager: SimulationConnectionManager,
    private val aabbTreeTripleBuffer: ThreadSafeTripleBuffer<AABBTree, DynamicAABBTree>
): SimulationDataProvider {

    private companion object {
        private val TAG = SimulationManager::class.simpleName
    }

    public fun create(
        centerWorldX: Int, centerWorldY: Int,
        width: Int, height: Int,
        transitionTable: CellStateTransitionTable,
        scope: CoroutineScope,
    ) {
        val id = simulationRepository.getNextId()
        val simulation = Simulation(id, width, height, transitionTable, scope)
        simulationRepository.put(simulation)
        simulationBoundsManager.create(id, centerWorldX, centerWorldY, width, height)
        aabbTreeTripleBuffer.update()
    }

    public fun connect(
        idA: Short, sideA: SimulationSocketSide,
        idB: Short, sideB: SimulationSocketSide
    ): Boolean {
        val simA = simulationRepository.get(idA)
        val simB = simulationRepository.get(idB)
        if (simA == null || simB == null) return false

        val socketA = simA.getSocket(sideA)
        val socketB = simB.getSocket(sideB)

        if (socketA.inSocket.connect(socketB.outSocket) && socketB.inSocket.connect(socketA.outSocket)) {
            socketA.connectedWithId = idB
            socketA.connectedWithSide = sideB
            socketB.connectedWithId = idA
            socketB.connectedWithSide = sideA

            val boundsA = simulationBoundsManager.get(idA)
            val boundsB = simulationBoundsManager.get(idB)
            if (boundsA == null || boundsB == null) return false
            simulationConnectionManager.rebuild(boundsA, sideA, boundsB, sideB)
            aabbTreeTripleBuffer.update()
            return true
        }
        return false
    }

    public fun move(id: Short, worldX: Int, worldY: Int) {
        val simulation = simulationRepository.get(id)
        if (simulation == null) {
            Gdx.app.error(TAG, "Unable to move: simulation with id $id was not found.")
            return
        }

        if (simulationBoundsManager.move(id, worldX, worldY)) {
            val boundsA = simulationBoundsManager.get(id)
            if (boundsA == null) return

            val leftSocket = simulation.getSocket(SimulationSocketSide.LEFT)
            val topSocket = simulation.getSocket(SimulationSocketSide.TOP)
            val rightSocket = simulation.getSocket(SimulationSocketSide.RIGHT)
            val bottomSocket = simulation.getSocket(SimulationSocketSide.BOTTOM)

            if (leftSocket.connectedWithId != null) {
                val sideA = SimulationSocketSide.LEFT
                val boundsB = simulationBoundsManager.get(leftSocket.connectedWithId!!)!!
                val sideB = leftSocket.connectedWithSide!!
                simulationConnectionManager.rebuild(boundsA, sideA, boundsB, sideB)
            }
            if (topSocket.connectedWithId != null) {
                val sideA = SimulationSocketSide.TOP
                val boundsB = simulationBoundsManager.get(topSocket.connectedWithId!!)!!
                val sideB = topSocket.connectedWithSide!!
                simulationConnectionManager.rebuild(boundsA, sideA, boundsB, sideB)
            }
            if (rightSocket.connectedWithId != null) {
                val sideA = SimulationSocketSide.RIGHT
                val boundsB = simulationBoundsManager.get(rightSocket.connectedWithId!!)!!
                val sideB = rightSocket.connectedWithSide!!
                simulationConnectionManager.rebuild(boundsA, sideA, boundsB, sideB)
            }
            if (bottomSocket.connectedWithId != null) {
                val sideA = SimulationSocketSide.BOTTOM
                val boundsB = simulationBoundsManager.get(bottomSocket.connectedWithId!!)!!
                val sideB = bottomSocket.connectedWithSide!!
                simulationConnectionManager.rebuild(boundsA, sideA, boundsB, sideB)
            }

            aabbTreeTripleBuffer.update()
        }

    }

    public override fun get(id: Short): Simulation? {
        return simulationRepository.get(id)
    }

}
