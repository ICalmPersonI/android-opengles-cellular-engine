package com.calmperson.cellularengine.domain.simulation.lookuptable;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE_LOG_2;
import static com.calmperson.cellularengine.domain.simulation.lookuptable.SimulationBoundsHelper.getBottomBound;
import static com.calmperson.cellularengine.domain.simulation.lookuptable.SimulationBoundsHelper.getEndBound;
import static com.calmperson.cellularengine.domain.simulation.lookuptable.SimulationBoundsHelper.getStartBound;
import static com.calmperson.cellularengine.domain.simulation.lookuptable.SimulationBoundsHelper.getTopBound;
import static com.calmperson.cellularengine.domain.simulation.lookuptable.SimulationBoundsHelper.isInBounds;
import static com.calmperson.cellularengine.domain.simulation.lookuptable.SimulationPlacementFinder.findFreePosition;


import com.calmperson.cellularengine.domain.simulation.model.SimulationBounds;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.shorts.Short2ObjectMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectOpenHashMap;

public class MutableSimulationLookupTable implements SimulationLookupTable {

    private final Short2ObjectOpenHashMap<SimulationBounds> table;

    public MutableSimulationLookupTable() {
        this.table = new Short2ObjectOpenHashMap<>();
    }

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
            SimulationBounds bounds = iterator.next().getValue();
            if (isInBounds(bounds, chunkX, chunkY, chunkX, chunkY)) {
                return bounds;
            }
        }
        return null;
    }

    public boolean isOverlapping(short simulationId, int start, int top, int end, int bottom) {
        ObjectIterator<Short2ObjectMap.Entry<SimulationBounds>> iterator = table.short2ObjectEntrySet().fastIterator();
        while (iterator.hasNext()) {
            SimulationBounds bounds = iterator.next().getValue();
            if (bounds.getSimulationId() == simulationId) continue;
            if (SimulationBoundsHelper.isOverlapping(bounds, start, top, end, bottom)) return true;
        }
        return false;
    }

    public boolean edit(
            short simulationId,
            int centerWorldX, int centerWorldY,
            int widthInChunks, int heightInChunks
    ) {
        SimulationBounds bounds = table.get(simulationId);
        if (bounds == null) return false;

        int centerChunkX = centerWorldX >> CHUNK_SIZE_LOG_2;
        int centerChunkY = centerWorldY >> CHUNK_SIZE_LOG_2;

        int startBound = getStartBound(centerChunkX, widthInChunks);
        int bottomBound = getBottomBound(centerChunkY, heightInChunks);
        int endBound = getEndBound(startBound, widthInChunks);
        int topBound = getTopBound(bottomBound, heightInChunks);

        if (isOverlapping(simulationId, startBound, topBound, endBound, bottomBound)) return false;

        bounds.setCenterChunkX(centerChunkX);
        bounds.setCenterChunkY(centerChunkY);
        bounds.setStartChunk(startBound);
        bounds.setTopChunk(topBound);
        bounds.setEndChunk(endBound);
        bounds.setBottomChunk(bottomBound);

        return true;
    }


    public SimulationBounds get(short simulationId) {
        return table.get(simulationId);
    }

    public void createAndPut(
            short simulationId,
            int centerWorldX, int centerWorldY,
            int widthInChunks, int heightInChunks
    ) {
        SimulationBounds bounds = findFreePosition(
                simulationId,
                centerWorldX, centerWorldY, widthInChunks, heightInChunks,
                this
        );
        table.put(simulationId, bounds);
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

    public Short2ObjectMap<SimulationBounds> getTable() {
        return table;
    }

}
