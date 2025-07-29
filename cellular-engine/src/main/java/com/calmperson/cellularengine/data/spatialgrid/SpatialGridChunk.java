package com.calmperson.cellularengine.data.spatialgrid;

import static com.calmperson.cellularengine.Constants.DEAD_CELL;


import java.util.Arrays;

public class SpatialGridChunk {

    private final short[] state;
    private final int size;
    private boolean dirty;
    private boolean dead;

    public SpatialGridChunk(int size) {
        this.state = new short[size * size];
        Arrays.fill(state, DEAD_CELL);
        this.size = size;
        this.dirty = true;
        this.dead = true;
    }

    public void put(int x, int y, short value) {
        if (value != DEAD_CELL) {
            dead = false;
        }
        int i = y * size + x;
        if (!dirty) {
            dirty = state[i] != value;
        }
        state[i] = value;
    }

    public short get(int x, int y) {
        int i = y * size + x;
        return state[i];
    }

    public void markClean() {
        dirty = false;
    }

    public void repaceWith(SpatialGridChunk chunk) {
        dead = true;
        short[] newState = chunk.getState();
        for (int i = 0; i < size * size; i++) {
            if (newState[i] != state[i]) {
                dirty = true;
            }
            state[i] = newState[i];
            if (state[i] != DEAD_CELL) {
                dead = false;
            }
        }
    }

    public void clear() {
        Arrays.fill(state, DEAD_CELL);
        dirty = true;
        dead = true;
    }

    public short[] getState() {
        return state;
    }

    public boolean isDirty() {
        return dirty;
    }

    public boolean isDead() {
        return dead;
    }
}
