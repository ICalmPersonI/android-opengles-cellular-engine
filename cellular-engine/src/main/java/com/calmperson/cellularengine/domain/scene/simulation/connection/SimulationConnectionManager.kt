package com.calmperson.cellularengine.domain.scene.simulation.connection;

import static com.calmperson.cellularengine.adapter.CoordinateAdapter.getX;
import static com.calmperson.cellularengine.adapter.CoordinateAdapter.getY;
import static com.calmperson.cellularengine.adapter.CoordinateAdapter.pack;

import com.calmperson.cellularengine.domain.scene.aabbtree.AABBTree;
import com.calmperson.cellularengine.domain.scene.aabbtree.DynamicAABBTree;
import com.calmperson.cellularengine.domain.scene.simulation.bounds.SimulationBounds;
import com.calmperson.cellularengine.domain.shape.polyline.Polyline;
import com.calmperson.cellularengine.domain.shape.polyline.PolylineBuilder;
import com.calmperson.cellularengine.domain.simulation.socket.SimulationSocketSide;
import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer;

import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongArrayList;

public class SimulationConnectionManager {

    private static final int OFFSET = Short.MAX_VALUE + 1; // 32768

    private static long createKey(
            short aId, short bId,
            SimulationSocketSide aSide, SimulationSocketSide bSide
    ) {
        int start = Math.min(aId, bId) + OFFSET;
        int end = Math.max(aId, bId) + OFFSET;

        int startSide = Math.min(aSide.ordinal(), bSide.ordinal());
        int endSide = Math.max(aSide.ordinal(), bSide.ordinal());

        return start | (long) end << 16 | (long) startSide << 32 | (long) endSide << 34;
    }

    private final ThreadSafeTripleBuffer<AABBTree, DynamicAABBTree> aabbTreeTripleBuffer;

    public SimulationConnectionManager(
            ThreadSafeTripleBuffer<AABBTree, DynamicAABBTree> aabbTreeTripleBuffer
    ) {
        this.aabbTreeTripleBuffer = aabbTreeTripleBuffer;
    }

    private final LongArrayList path = new LongArrayList();

    public void rebuild(
            SimulationBounds boundsA, SimulationSocketSide sideA,
            SimulationBounds boundsB, SimulationSocketSide sideB
    ) {

        path.clear();

        long start = boundsA.positionForSide(sideA);
        long end = boundsB.positionForSide(sideB);
        build(start, end, boundsA, boundsB);

        long connectionKey = createKey(
                boundsA.getSimulationId(), boundsB.getSimulationId(),
                sideA, sideB
        );

        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;

        for (int i = 0; i < path.size(); i++) {
            int x = getX(path.getLong(i));
            int y = getY(path.getLong(i));
            minX = Math.min(x, minX);
            minY = Math.min(y, minY);
            maxX = Math.max(x, maxX);
            maxY = Math.max(y, maxY);
        }

        Polyline polyline = Polyline.Companion.of(connectionKey, PolylineBuilder.INSTANCE.build(path), minX, minY, maxX, maxY);

        aabbTreeTripleBuffer.getBack().remove(connectionKey);
        aabbTreeTripleBuffer.getBack().insert(polyline);
        aabbTreeTripleBuffer.update();
    }

    private final LongArrayFIFOQueue deque = new LongArrayFIFOQueue();
    private final Long2LongOpenHashMap history = new Long2LongOpenHashMap();

    private boolean build(long start, long end, SimulationBounds startBounds, SimulationBounds endBounds) {
        deque.clear();
        history.clear();

        deque.enqueueFirst(start);
        history.put(start, -1);

        while (!deque.isEmpty()) {
            var size = deque.size();
            while (size > 0) {
                long first = deque.dequeueLong();

                int x = getX(first);
                int y = getY(first);
                long left = pack(x - 1, y);
                long top = pack(x, y + 1);
                long right = pack(x + 1, y);
                long bottom = pack(x, y - 1);

                if (first == end) {
                    path.add(pack(endBounds.getCenterChunkX(), endBounds.getCenterChunkY()));
                    path.add(end);
                    var curr = history.get(first);
                    while (curr != -1L) {
                        path.add(curr);
                        curr = history.get(curr);
                    }
                    path.add(pack(startBounds.getCenterChunkX(), startBounds.getCenterChunkY()));
                    return true;
                }

                if ((!history.containsKey(left) && !startBounds.contains(x - 1, y) && !endBounds.contains(x - 1, y)) || left == end) {
                    deque.enqueue(left);
                    history.put(left, first);
                }
                if ((!history.containsKey(top) && !startBounds.contains(x, y + 1) && !endBounds.contains(x, y + 1)) || top == end) {
                    deque.enqueue(top);
                    history.put(top, first);
                }
                if ((!history.containsKey(right) && !startBounds.contains(x + 1, y) && !endBounds.contains(x + 1, y)) || right == end) {
                    deque.enqueue(right);
                    history.put(right, first);
                }
                if ((!history.containsKey(bottom) && !startBounds.contains(x, y - 1) && !endBounds.contains(x, y - 1)) || bottom == end) {
                    deque.enqueue(bottom);
                    history.put(bottom, first);
                }

                size--;
            }
        }

        return false;
    }



}
