package com.calmperson.cellularengine.domain.scene.simulation.connection

import com.calmperson.cellularengine.domain.scene.aabbtree.AABBTree
import com.calmperson.cellularengine.domain.scene.aabbtree.DynamicAABBTree
import com.calmperson.cellularengine.domain.scene.simulation.bounds.SimulationBounds
import com.calmperson.cellularengine.domain.shape.polyline.PolylineAssembler
import com.calmperson.cellularengine.domain.simulation.socket.SimulationSocketSide
import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer
import kotlin.math.max
import kotlin.math.min

public class SimulationConnectionManager(
    private val aabbTreeTripleBuffer: ThreadSafeTripleBuffer<AABBTree, DynamicAABBTree>
) {

    private companion object {
        private const val OFFSET: Int = Short.Companion.MAX_VALUE + 1 // 32768

        private fun createKey(
            aId: Short, bId: Short,
            aSide: SimulationSocketSide, bSide: SimulationSocketSide,
        ): Long {
            val start: Int = min(aId.toInt(), bId.toInt()) + OFFSET
            val end: Int = max(aId.toInt(), bId.toInt()) + OFFSET

            val startSide = min(aSide.ordinal, bSide.ordinal)
            val endSide = max(aSide.ordinal, bSide.ordinal)

            return start.toLong() or (end.toLong() shl 16) or (startSide.toLong() shl 32) or (endSide.toLong() shl 34)
        }
    }

    private val pathFinder = SimulationConnectionPathFinder()
    private val polylineAssembler = PolylineAssembler()

    public fun rebuild(
        boundsA: SimulationBounds, sideA: SimulationSocketSide,
        boundsB: SimulationBounds, sideB: SimulationSocketSide,
    ) {
        val start = boundsA.positionForSide(sideA)
        val end = boundsB.positionForSide(sideB)
        pathFinder.find(start, end, boundsA, boundsB)

        val connectionKey: Long = createKey(
            boundsA.simulationId, boundsB.simulationId,
            sideA, sideB
        )

        val polyline = polylineAssembler.assemble(connectionKey, pathFinder.path)
        if (polyline == null) return

        aabbTreeTripleBuffer.back.remove(connectionKey)
        aabbTreeTripleBuffer.back.insert(polyline)
        aabbTreeTripleBuffer.update()
    }
}