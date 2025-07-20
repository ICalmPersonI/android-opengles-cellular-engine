package com.calmperson.cellularengine.field.chunk;

import static com.calmperson.cellularengine.Constants.DEAD_CELL_VALUE;

import java.util.Arrays;

public class GreedyMerge {

    private final long[] buffer;
    private final boolean[] visited;
    private final int chunkSize;

    private int bIndex = 0;

    public GreedyMerge(int chunkSize) {
        this.buffer = new long[chunkSize * chunkSize * 5];
        this.visited = new boolean[chunkSize * chunkSize];
        this.chunkSize = chunkSize;
    }

    public void merge(long[] state, int xOffset, int yOffset) {
        clear();

        for (int y = 0; y < chunkSize; y++) {
            for (int x = 0; x < chunkSize; x++) {
                int i = y * chunkSize + x;
                if (state[i] == DEAD_CELL_VALUE || visited[i]) continue;

                long cell = state[i];
                int width = 1, height = 1;


                while (x + width < chunkSize &&
                        state[y * chunkSize + x + width] != DEAD_CELL_VALUE &&
                        cell == state[y * chunkSize + x + width] &&
                        !visited[y * chunkSize + x + width]) {
                    width++;
                }


                boolean canExpand = true;
                while (y + height < chunkSize && canExpand) {
                    for (int dx = 0; dx < width; dx++) {
                        int idx = (y + height) * chunkSize + x + dx;
                        if (state[idx] == DEAD_CELL_VALUE ||
                                visited[idx] ||
                                state[idx] != cell) {
                            canExpand = false;
                            break;
                        }
                    }
                    if (canExpand) height++;
                }


                for (int dy = 0; dy < height; dy++) {
                    for (int dx = 0; dx < width; dx++) {
                        visited[(y + dy) * chunkSize + x + dx] = true;
                    }
                }


                buffer[bIndex++] = globalX(xOffset, x);
                buffer[bIndex++] = globalY(yOffset, y);
                buffer[bIndex++] = globalX(xOffset, x + width);
                buffer[bIndex++] = globalY(yOffset, y + height);
                buffer[bIndex++] = cell;
            }
        }
    }


    public long[] getBuffer() {
        return buffer;
    }

    public int getBufferSize() {
        return bIndex + 1;
    }

    private void clear() {
        Arrays.fill(visited, false);
        Arrays.fill(buffer, 0);
        bIndex = 0;
    }

    private int globalX(int offset, int x) {
        return offset * chunkSize + x;
    }

    private int globalY(int offset, int y) {
        return offset * chunkSize + y;
    }

}
