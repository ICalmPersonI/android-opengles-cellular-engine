package com.calmperson.cellularengine.domain.simulation


import com.badlogic.gdx.Gdx
import com.calmperson.cellularengine.domain.cellstate.CellStateTransitionTable
import com.calmperson.cellularengine.domain.scene.aabbtree.DynamicAABBTree
import com.calmperson.cellularengine.domain.scene.aabbtree.AABBTree
import com.calmperson.cellularengine.domain.scene.simulation.bounds.SimulationBoundsManager
import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer
import kotlinx.coroutines.CoroutineScope


public class SimulationManager(
    private val simulationRepository: SimulationRepository,
    private val simulationBoundsManager: SimulationBoundsManager,
    private val simulationBoundsAABBTreeTripleBuffer: ThreadSafeTripleBuffer<AABBTree, DynamicAABBTree>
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
        simulationBoundsAABBTreeTripleBuffer.update()
    }

    public fun move(id: Short, worldX: Int, worldY: Int) {
        val simulation = simulationRepository.get(id)
        if (simulation == null) {
            Gdx.app.error(TAG, "Unable to move: simulation with id $id was not found.")
            return
        }

        if (simulationBoundsManager.move(id, worldX, worldY)) {
            simulationBoundsAABBTreeTripleBuffer.update()
        }

    }

    public override fun get(id: Short): Simulation? {
        return simulationRepository.get(id)
    }

}
