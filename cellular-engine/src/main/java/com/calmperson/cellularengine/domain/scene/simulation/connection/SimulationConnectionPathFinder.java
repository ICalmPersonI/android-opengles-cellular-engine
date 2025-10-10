package com.calmperson.cellularengine.domain.scene.simulation.connection;

import static com.calmperson.cellularengine.adapter.CoordinateAdapter.getX;
import static com.calmperson.cellularengine.adapter.CoordinateAdapter.getY;
import static com.calmperson.cellularengine.adapter.CoordinateAdapter.pack;

import com.calmperson.cellularengine.domain.scene.simulation.bounds.SimulationBounds;

import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongArrayList;

public class SimulationConnectionPathFinder {

    private static final int[][] dirs = new int[][] {
            new int[] { -1, 0 }, new int[] { 1, 0 }, new int[] { 0, -1 }, new int[] { 0, 1 }
    };

    private final LongArrayList path = new LongArrayList();
    private final LongArrayFIFOQueue deque = new LongArrayFIFOQueue();
    private final Long2LongOpenHashMap history = new Long2LongOpenHashMap();

    public void find(long start, long end, SimulationBounds startBounds, SimulationBounds endBounds) {
        path.clear();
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

                if (first == end) {
                    path.add(pack(endBounds.getCenterChunkX(), endBounds.getCenterChunkY()));
                    path.add(end);
                    var curr = history.get(first);
                    while (curr != -1L) {
                        path.add(curr);
                        curr = history.get(curr);
                    }
                    path.add(pack(startBounds.getCenterChunkX(), startBounds.getCenterChunkY()));
                    return;
                }

                for (int i = 0; i < 4; i++) {
                    int nextX = x + dirs[i][0];
                    int nextY = y + dirs[i][1];
                    long key = pack(nextX, nextY);
                    if ((!history.containsKey(key) && !startBounds.contains(nextX, nextY) && !endBounds.contains(nextX, nextY)) || key == end) {
                        deque.enqueue(key);
                        history.put(key, first);
                    }
                }

                size--;
            }
        }
    }

    public LongArrayList getPath() {
        return path;
    }
}
