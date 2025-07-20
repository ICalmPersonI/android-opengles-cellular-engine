package com.calmperson.cellularengine.field.chunk;

import com.calmperson.cellularengine.data.celldataholder.CellDataHolder;

import java.util.Arrays;

public class GreedyMerge {

    private final int[] buffer;
    private final boolean[] visited;
    private final int chunkSize;

    private int bIndex = 0;

    public GreedyMerge(int chunkSize) {
        this.buffer = new int[chunkSize * chunkSize * 4];
        this.visited = new boolean[chunkSize * chunkSize];
        this.chunkSize = chunkSize;
    }

    public void merge(boolean[] isAlive, CellDataHolder cellDataHolder, int xOffset, int yOffset) {
        clear();

        for (int y = 0; y < chunkSize; y++) {
            for (int x = 0; x < chunkSize; x++) {
                int i = y * chunkSize + x;
                if (!isAlive[i] || visited[i]) continue;

                int cellX = xOffset * chunkSize + x;
                int cellY = yOffset * chunkSize + y;
                long state = cellDataHolder.get(cellX, cellY);

                int width = 1;
                int height = 1;

                while (x + width < chunkSize &&
                        isAlive[i + width] &&
                        state == cellDataHolder.get(globalX(xOffset, x + width), globalY(yOffset, y)) &&
                        !visited[i + width]
                ) {
                    width++;
                }

                boolean canExpand = true;
                while (y + height < chunkSize && canExpand) {
                    for (int dx = 0; dx < width; dx++) {
                        int di = (y + height) * chunkSize + x + dx;
                        if (!isAlive[di] || visited[di] || state != cellDataHolder.get(globalX(xOffset, x + dx), globalY(yOffset, y + height))) {
                            canExpand = false;
                            break;
                        }
                    }
                    if (canExpand) height++;
                }

                for (int dy = 0; dy < height; dy++) {
                    for (int dx = 0; dx < width; dx++) {
                        int di = (y + dy) * chunkSize + x + dx;
                        visited[di] = true;
                    }
                }

                buffer[bIndex++] = globalX(xOffset, x); buffer[bIndex++] = globalY(yOffset, y);
                buffer[bIndex++] = globalX(xOffset, x + width); buffer[bIndex++] = globalY(yOffset, y + height);
            }
        }
    }


    public int[] getBuffer() {
        return buffer;
    }

    public int getBufferSize() {
        return bIndex + 1;
    }

    private void clear() {
        Arrays.fill(visited, false);
        bIndex = 0;
    }

    private int globalX(int offset, int x) {
        return offset * chunkSize + x;
    }

    private int globalY(int offset, int y) {
        return offset * chunkSize + y;
    }

}
