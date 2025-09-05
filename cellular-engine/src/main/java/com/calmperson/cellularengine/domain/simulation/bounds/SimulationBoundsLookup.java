package com.calmperson.cellularengine.domain.simulation.bounds;

import static com.calmperson.cellularengine.adapter.CoordinateAdapter.pack;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.shorts.Short2IntMap;
import it.unimi.dsi.fastutil.shorts.Short2IntOpenHashMap;

public class SimulationBoundsLookup {

    protected final Long2ObjectMap<SimulationBounds> lookup = new Long2ObjectOpenHashMap<>();
    protected final Short2IntMap layer = new Short2IntOpenHashMap();
    private int maxLayer = 0;

    public void increaseLayer(short simulationId) {
        layer.put(simulationId, maxLayer++);
    }

    public int getLayer(short simulationId) {
        if (!layer.containsKey(simulationId)) return 0;
        return layer.get(simulationId);
    }

    public SimulationBounds getBounds(long key) {
        return lookup.get(key);
    }

    public void copy(MutableSimulationBoundsLookup from) {
        lookup.clear();
        layer.clear();

        for (MutableSimulationBounds b : from.getAllBounds()) {
            SimulationBounds immutable = b.asImmutable();
            for (int x = b.getStartChunk(); x <= b.getEndChunk(); x++) {
                for (int y = b.getBottomChunk(); y <= b.getTopChunk(); y++) {
                    lookup.put(pack(x, y), immutable);
                }
            }
        }

        for (Short2IntMap.Entry entry : from.layer.short2IntEntrySet()) {
            layer.put(entry.getShortKey(), entry.getIntValue());
        }

    }

}
