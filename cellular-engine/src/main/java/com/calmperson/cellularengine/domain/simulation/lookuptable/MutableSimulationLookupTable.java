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
            if (start <= chunkX && end >= chunkX && top <= chunkY && bottom >= chunkY) {
                return obj;
            }
        }
        return null;
    }

    public void edit(short simulationId, int newChunkX, int newChunkY) {
        SimulationBounds bounds = table.get(simulationId);
        int width = bounds.getEndChunk() - bounds.getStartChunk();
        int height = bounds.getBottomChunk() - bounds.getTopChunk();
        bounds.setStartChunk(newChunkX);
        bounds.setTopChunk(newChunkY);
        bounds.setEndChunk(newChunkX + width);
        bounds.setBottomChunk(newChunkY + height);
    }

    public void put(short simulationId, int startChunk, int topChunk, int endChunk, int bottomChunk) {
        table.put(simulationId, new SimulationBounds(simulationId, startChunk, topChunk, endChunk, bottomChunk));
    }

    public Short2ObjectMap<SimulationBounds> getTable() {
        return table;
    }

    public void replace(MutableSimulationLookupTable table) {
        this.table.clear();
        for (Short2ObjectMap.Entry<SimulationBounds> obj : table.getTable().short2ObjectEntrySet()) {
            this.table.put(obj.getShortKey(), obj.getValue());
        }
    }
}
