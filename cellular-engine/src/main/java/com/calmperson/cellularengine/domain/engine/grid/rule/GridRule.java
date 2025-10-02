package com.calmperson.cellularengine.domain.engine.grid.rule;

import static com.calmperson.cellularengine.Constants.CELL_STATES_NUMBER;
import static com.calmperson.cellularengine.adapter.CoordinateAdapter.getX;
import static com.calmperson.cellularengine.adapter.CoordinateAdapter.getY;

import com.calmperson.cellularengine.domain.spatialgrid.MutableSpatialGrid;
import com.calmperson.cellularengine.domain.engine.grid.neighborhood.Moore;
import com.calmperson.cellularengine.domain.engine.grid.neighborhood.Neighborhood;
import com.calmperson.cellularengine.domain.engine.grid.neighborhood.VonNeumann;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid;

import java.util.ArrayList;

public abstract class GridRule {

    static class Context {
        public String name;
        public String neighborhood;
        public ArrayList<LutEntry> lut;

        static class LutEntry {
            public byte current;
            public byte neighbors;
            public byte next;

            public LutEntry() { }

            public LutEntry(byte current, byte neighbors, byte next) {
                this.current = current;
                this.neighbors = neighbors;
                this.next = next;
            }
        }

        public Context() { }

        public Context(String name, String neighborhood, ArrayList<LutEntry> lut) {
            this.name = name;
            this.neighborhood = neighborhood;
            this.lut = lut;
        }

    }

    private final byte[][] lut = new byte[CELL_STATES_NUMBER][24 * 8];
    private final Neighborhood neighborhood;

    private MutableSpatialGrid buffer;

    public GridRule(Context context) {
        if (context.neighborhood.equals(Moore.ID)) {
            this.neighborhood = new Moore();
        } else if (context.neighborhood.equals(VonNeumann.ID)) {
            this.neighborhood = new VonNeumann();
        } else {
            throw new IllegalArgumentException();
        }

        for (Context.LutEntry entry : context.lut) {
            lut[entry.current][entry.neighbors] = entry.next;
        }
    }


    public void step(SpatialGrid currentGen, long[] candidates, int candidatesBufferSize) {
        for (int i = 0; i < candidatesBufferSize; i++) {
            long key = candidates[i];

            int x = getX(key);
            int y = getY(key);

            long packed = currentGen.getCellState(x, y);
            int neighbors = (int) (packed >>> 16);
            byte state = (byte) (packed & 0xFF);

            buffer.put(x, y, lut[state][neighbors]);
        }
    }

    public Neighborhood getNeighborhood() {
        return neighborhood;
    }

    public void setBuffer(MutableSpatialGrid buffer) {
        this.buffer = buffer;
    }
}
