package com.calmperson.cellularengine.domain.simulation.lookuptable;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE_LOG_2;

import com.calmperson.cellularengine.domain.simulation.model.SimulationBounds;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.shorts.Short2ObjectMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectOpenHashMap;

public class MutableSimulationLookupTable implements SimulationLookupTable {

    private final Short2ObjectOpenHashMap<SimulationBounds> table = new Short2ObjectOpenHashMap<>();

    @Override
    public SimulationBounds get(int worldX, int worldY) {
        int chunkX = worldX >> CHUNK_SIZE_LOG_2;
        int chunkY = worldY >> CHUNK_SIZE_LOG_2;
        return getByChunk(chunkX, chunkY);
    }

    @Override
    public SimulationBounds getByChunk(int chunkX, int chunkY) {
        ObjectIterator<Short2ObjectMap.Entry<SimulationBounds>> iterator = table.short2ObjectEntrySet().fastIterator();
        while (iterator.hasNext()) {
            SimulationBounds obj = iterator.next().getValue();
            int start = obj.getStartChunk();
            int top = obj.getTopChunk();
            int end = obj.getEndChunk();
            int bottom = obj.getBottomChunk();
            if (start <= chunkX && end >= chunkX && bottom <= chunkY && chunkY <= top) {
                return obj;
            }
        }
        return null;
    }

    public SimulationBounds get(short simulationId) {
        return table.get(simulationId);
    }

    public void put(SimulationBounds simulationBounds) {
        table.put(simulationBounds.getSimulationId(), simulationBounds);
    }

    public Short2ObjectMap<SimulationBounds> getTable() {
        return table;
    }

    public void copy(MutableSimulationLookupTable table) {
        this.table.clear();
        for (Short2ObjectMap.Entry<SimulationBounds> obj : table.getTable().short2ObjectEntrySet()) {
            SimulationBounds old = obj.getValue();
            this.table.put(
                    obj.getShortKey(),
                    new SimulationBounds(
                            old.getSimulationId(),
                            old.getCenterChunkX(),
                            old.getCenterChunkY(),
                            old.getStartChunk(),
                            old.getTopChunk(),
                            old.getEndChunk(),
                            old.getBottomChunk()
                    )
            );
        }
    }
}
