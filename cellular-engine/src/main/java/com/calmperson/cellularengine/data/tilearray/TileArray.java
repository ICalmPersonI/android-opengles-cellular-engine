package com.calmperson.cellularengine.data.tilearray;

import static com.calmperson.cellularengine.Constants.DEAD_CELL;

import java.util.Arrays;
import java.util.PrimitiveIterator;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;

public class TileArray implements Iterable<Long> {

    private final int tileSize;
    private int index = 0;

    private final ObjectArrayList<long[]> tiles = new ObjectArrayList<>();

    public TileArray(int tileSize) {
        this.tileSize = tileSize;
        tiles.add(createTile());
    }


    public void add(long value) {
        int tileIndex = Math.floorDiv(index, tileSize);
        int localIndex = index % tileSize;
        if (tileIndex >= tiles.size()) {
            tiles.add(createTile());
        }
        tiles.get(tileIndex)[localIndex] = value;
        index++;
    }

    public void remove(long value) {

    }

    public void addAll(TileArray array) {
        PrimitiveIterator.OfLong iterator = array.iterator();
        while (iterator.hasNext()) {
            add(iterator.nextLong());
        }
    }

    public void clear() {
        for (long[] tile : tiles) {
            Arrays.fill(tile, DEAD_CELL);
        }
        index = 0;
    }

    private long[] createTile() {
        long[] tile = new long[tileSize];
        Arrays.fill(tile, DEAD_CELL);
        return tile;
    }

    @Override
    public PrimitiveIterator.OfLong iterator() {
        return new PrimitiveIterator.OfLong() {
            private int i = 0;

            @Override
            public boolean hasNext() {
                return i < index;
            }

            @Override
            public long nextLong() {
                int tileIndex = Math.floorDiv(i, tileSize);
                int localIndex = i % tileSize;
                i++;
                return tiles.get(tileIndex)[localIndex];
            }
        };
    }
}
