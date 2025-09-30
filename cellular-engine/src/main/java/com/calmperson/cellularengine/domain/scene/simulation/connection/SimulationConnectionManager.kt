package com.calmperson.cellularengine.domain.scene.simulation.connection

import com.calmperson.cellularengine.adapter.CoordinateAdapter.getX
import com.calmperson.cellularengine.adapter.CoordinateAdapter.getY
import com.calmperson.cellularengine.adapter.CoordinateAdapter.pack
import com.calmperson.cellularengine.domain.scene.dynamicaabbtree.DynamicAABBTree
import com.calmperson.cellularengine.domain.scene.dynamicaabbtree.StaticAABBTree
import com.calmperson.cellularengine.domain.scene.simulation.bounds.SimulationBounds
import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer
import com.calmperson.cellularengine.domain.scene.simulation.connection.SimulationConnectionSegment.SegmentType
import com.calmperson.cellularengine.domain.simulation.socket.SimulationSocketSide
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue
import it.unimi.dsi.fastutil.longs.LongArrayList
import it.unimi.dsi.fastutil.objects.ObjectArrayList

public class SimulationConnectionManager {

    public companion object {

        private const val OFFSET = Short.MAX_VALUE + 1 // 32768

        public fun createKey(
            aId: Short, bId: Short,
            aSide: SimulationSocketSide, bSide: SimulationSocketSide
        ): Int {
            val start = minOf(aId, bId)
            val end = maxOf(aId, bId)

            val ux = start.toInt() and 0xFFFF
            val uy = end.toInt() and 0xFFFF

            val startSide = minOf(aSide.ordinal, bSide.ordinal)
            val endSide = maxOf(aSide.ordinal, bSide.ordinal)

            return ((((ux shl 16) or uy) shl 4) or (startSide shl 2) or endSide) + OFFSET
        }

    }

    private enum class Direction {
        UP, DOWN, LEFT, RIGHT
    }

    private val aabbTreeTripleBuffer: ThreadSafeTripleBuffer<StaticAABBTree, DynamicAABBTree>
    private val connections: Int2ObjectOpenHashMap<ObjectArrayList<SimulationConnectionSegment>>
    private val segmentTypeLookup: Array<Array<SegmentType?>>

    public constructor(aabbTreeTripleBuffer: ThreadSafeTripleBuffer<StaticAABBTree, DynamicAABBTree>) {
        this.aabbTreeTripleBuffer = aabbTreeTripleBuffer
        this.connections = Int2ObjectOpenHashMap()
        this.segmentTypeLookup = Array(4) { Array<SegmentType?>(4) { null } }

        //          curr                        new
        segmentTypeLookup[Direction.UP.ordinal][Direction.UP.ordinal] = SegmentType.LINE_VERTICAL
        segmentTypeLookup[Direction.DOWN.ordinal][Direction.DOWN.ordinal] = SegmentType.LINE_VERTICAL
        segmentTypeLookup[Direction.LEFT.ordinal][Direction.LEFT.ordinal] = SegmentType.LINE_HORIZONTAL
        segmentTypeLookup[Direction.RIGHT.ordinal][Direction.RIGHT.ordinal] = SegmentType.LINE_HORIZONTAL

        segmentTypeLookup[Direction.UP.ordinal][Direction.LEFT.ordinal] = SegmentType.ARC_BOTTOM_LEFT
        segmentTypeLookup[Direction.UP.ordinal][Direction.RIGHT.ordinal] = SegmentType.ARC_BOTTOM_RIGHT

        segmentTypeLookup[Direction.DOWN.ordinal][Direction.LEFT.ordinal] = SegmentType.ARC_TOP_LEFT
        segmentTypeLookup[Direction.DOWN.ordinal][Direction.RIGHT.ordinal] = SegmentType.ARC_TOP_RIGHT

        segmentTypeLookup[Direction.LEFT.ordinal][Direction.UP.ordinal] = SegmentType.ARC_TOP_RIGHT
        segmentTypeLookup[Direction.LEFT.ordinal][Direction.DOWN.ordinal] = SegmentType.ARC_BOTTOM_RIGHT

        segmentTypeLookup[Direction.RIGHT.ordinal][Direction.UP.ordinal] = SegmentType.ARC_TOP_LEFT
        segmentTypeLookup[Direction.RIGHT.ordinal][Direction.DOWN.ordinal] = SegmentType.ARC_BOTTOM_LEFT
    }

    private val path = LongArrayList()

    public fun rebuild(
        boundsA: SimulationBounds, sideA: SimulationSocketSide,
        boundsB: SimulationBounds, sideB: SimulationSocketSide
    ) {
        val a = boundsA.positionForSide(sideA)
        val aCenter = pack(boundsA.centerChunkX, boundsA.centerChunkY)
        val b = boundsB.positionForSide(sideB)
        val bCenter = pack(boundsB.centerChunkX, boundsB.centerChunkY)

        val connectionKey = createKey(
            boundsA.simulationId, boundsB.simulationId,
            sideA, sideB
        )
        connections.computeIfAbsent(connectionKey) { k -> ObjectArrayList() }

        remove(connectionKey)

        path.clear()
        build(a, b, aCenter, bCenter)

        var i = 1
        while (i < path.size - 1) {
            val prevX = getX(path.getLong(i - 1))
            val prevY = getY(path.getLong(i - 1))
            val currX = getX(path.getLong(i))
            val currY = getY(path.getLong(i))
            val nextX = getX(path.getLong(i + 1))
            val nextY = getY(path.getLong(i + 1))

            val currentDirection = determineCurrentDirection(prevX, prevY, currX, currY)
            val newDirection = determineNewDirection(currX, currY, nextX, nextY)

            try {
                val segmentType = segmentTypeLookup[currentDirection.ordinal][newDirection.ordinal]!!
                val segment = SimulationConnectionSegment(connectionKey, currX, currY, segmentType)
                connections.get(connectionKey)!!.add(segment)
                aabbTreeTripleBuffer.back.insert(segment)
            } catch (e: NullPointerException) {

            }

            i++
        }
    }

    private fun remove(key: Int) {
        connections.get(key)?.let { segments ->
            for (segment in segments) {
                //aabbTreeTripleBuffer.back.remove(segment)
            }
            segments.clear()
        }
    }


    private val dequeue = LongArrayFIFOQueue()
    private val history = Long2LongOpenHashMap()

    private fun build(start: Long, end: Long, centerStart: Long, centerEnd: Long): Boolean {
        dequeue.clear()
        history.clear()

        dequeue.enqueueFirst(start)
        history.put(start, -1)

        val aabbTree = aabbTreeTripleBuffer.back
        while (!dequeue.isEmpty) {
            var size = dequeue.size()
            while (size > 0) {
                val first = dequeue.dequeueLong()

                val x = getX(first)
                val y = getY(first)
                val left = pack(x - 1, y)
                val top = pack(x, y + 1)
                val right = pack(x + 1, y)
                val bottom = pack(x, y - 1)

                if (first == end) {
                    path.add(centerEnd)
                    path.add(end)
                    var curr = history.get(first)
                    while (curr != -1L) {
                        path.add(curr)
                        curr = history.get(curr)
                    }
                    path.add(centerStart)
                    return true
                }

                if ((!history.containsKey(left) && !aabbTree.contains(x - 1, y, SimulationBounds::class.java)) || left == end) {
                    dequeue.enqueue(left)
                    history.put(left, first)
                }
                if ((!history.containsKey(top) && !aabbTree.contains(x, y + 1, SimulationBounds::class.java)) || top == end) {
                    dequeue.enqueue(top)
                    history.put(top, first)
                }
                if ((!history.containsKey(right) && !aabbTree.contains(x + 1, y, SimulationBounds::class.java)) || right == end) {
                    dequeue.enqueue(right)
                    history.put(right, first)
                }
                if ((!history.containsKey(bottom) && !aabbTree.contains(x, y - 1, SimulationBounds::class.java)) || bottom == end) {
                    dequeue.enqueue(bottom)
                    history.put(bottom, first)
                }

                size--
            }
        }

        return false
    }

    private fun determineCurrentDirection(prevX: Int, prevY: Int, currX: Int, currY: Int): Direction {
        return if (currX > prevX) Direction.RIGHT
        else if (currX < prevX) Direction.LEFT
        else if (currY < prevY) Direction.DOWN
        else Direction.UP
    }

    private fun determineNewDirection(currX: Int, currY: Int, nextX: Int, nextY: Int): Direction {
        return if (nextX > currX) Direction.RIGHT
        else if (nextX < currX) Direction.LEFT
        else if (nextY < currY) Direction.DOWN
        else Direction.UP
    }

}