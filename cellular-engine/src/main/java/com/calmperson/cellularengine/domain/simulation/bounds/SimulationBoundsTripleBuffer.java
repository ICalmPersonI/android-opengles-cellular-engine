package com.calmperson.cellularengine.domain.simulation.bounds;

import static com.calmperson.cellularengine.adapter.CoordinateAdapter.pack;

import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectOpenHashMap;

public class SimulationBoundsTripleBuffer extends ThreadSafeTripleBuffer<Long2ObjectMap<SimulationBounds>, Short2ObjectMap<SimulationBounds>> {

    private Long2ObjectMap<SimulationBounds> active = new Long2ObjectOpenHashMap<>();
    private Long2ObjectMap<SimulationBounds> pending = new Long2ObjectOpenHashMap<>();
    private final Short2ObjectMap<SimulationBounds> modifier = new Short2ObjectOpenHashMap<>();

    @Override
    public void swap() {
        if (!getHasChanged().get()) return;

        Long2ObjectMap<SimulationBounds> temp = active;
        active = pending;
        pending = temp;

        getHasChanged().set(false);
    }

    @Override
    public void update() {
        pending.clear();
        for (SimulationBounds bounds : modifier.values()) {
            SimulationBounds value = bounds.copy();
            for (int x = value.getStartChunk(); x <= value.getEndChunk(); x++) {
                for (int y = value.getBottomChunk(); y <= value.getTopChunk(); y++) {
                    pending.put(pack(x, y), value);
                }
            }
        }
        getHasChanged().set(true);
    }

    @Override
    protected Long2ObjectMap<SimulationBounds> getActive() {
        return active;
    }

    @Override
    protected void setActive(Long2ObjectMap<SimulationBounds> long2ShortMap) {
    }

    @Override
    protected Long2ObjectMap<SimulationBounds> getPending() {
        return pending;
    }

    @Override
    protected void setPending(Long2ObjectMap<SimulationBounds> long2ShortMap) { }

    @Override
    public Short2ObjectMap<SimulationBounds> getModifier() {
        return modifier;
    }

}
