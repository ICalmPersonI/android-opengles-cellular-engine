package com.calmperson.cellularengine.rule;

import static com.calmperson.cellularengine.Constants.DEAD_CELL_VALUE;

import com.calmperson.cellularengine.contoller.UpdateController;


import it.unimi.dsi.fastutil.longs.Long2BooleanMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import kotlinx.coroutines.CoroutineScope;

public class GameOfLife extends Rule {

    public GameOfLife(UpdateController updateController, CoroutineScope coroutineScope) {
        super(updateController, coroutineScope);
    }

    @Override
    protected void step(Long2BooleanMap cells) {
        int m = cells.size();
        int n = m * 9;

        long[] candidates = new long[n];
        int index = 0;
        LongIterator iterator = cells.keySet().longIterator();
        while (iterator.hasNext()) {
            long key = iterator.nextLong();
            int x = getX(key);
            int y = getY(key);
            for (int i = -1; i <= 1; i++) {
                for (int j = -1; j <= 1; j++) {
                    candidates[index++] = pack(x + i, y + j);
                }
            }
        }

        long[] nextGen = new long[n];
        for (int i = 0; i < n; i++) {
            long key = candidates[i];
            int x = getX(key);
            int y = getY(key);
            int neighbors = countNeighbors(cells, x, y);
            boolean isAlive = cells.get(key);
            if (isAlive && (neighbors == 2 || neighbors == 3)) {
                nextGen[i] = key;
            } else if (!isAlive && neighbors == 3) {
                nextGen[i] = pack(x, y);
            } else {
                nextGen[i] = DEAD_CELL_VALUE;
            }
        }

        update(nextGen);
    }

    private int countNeighbors(Long2BooleanMap cells, int x, int y) {
        int count = 0;
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if (i == 0 && j == 0) continue;
                if (cells.containsKey(pack(x + i, y + j))) count++;
            }
        }
        return count;
    }

}
