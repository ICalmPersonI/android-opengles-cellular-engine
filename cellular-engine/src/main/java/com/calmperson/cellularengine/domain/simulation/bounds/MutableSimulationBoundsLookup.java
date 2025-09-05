package com.calmperson.cellularengine.domain.simulation.bounds;

import it.unimi.dsi.fastutil.objects.ObjectCollection;
import it.unimi.dsi.fastutil.shorts.Short2ObjectMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectOpenHashMap;

public class MutableSimulationBoundsLookup extends SimulationBoundsLookup {

    private final Short2ObjectMap<MutableSimulationBounds> bounds = new Short2ObjectOpenHashMap<>();

    public SimulationBounds getBounds(short simulationId) {
        return bounds.get(simulationId);
    }

    public void put(short simulationId, MutableSimulationBounds value) {
        bounds.put(simulationId, value);
        increaseLayer(simulationId);
    }

    public void edit(
            short simulationId,
            int centerWorldX, int centerWorldY,
            int widthInChunks, int heightInChunks
    ) {
        if (!bounds.containsKey(simulationId)) return;
        MutableSimulationBounds retrieved = bounds.get(simulationId);
        retrieved.update(simulationId, centerWorldX, centerWorldY, widthInChunks, heightInChunks);
        increaseLayer(simulationId);
    }

    public ObjectCollection<MutableSimulationBounds> getAllBounds() {
        return bounds.values();
    }
}
