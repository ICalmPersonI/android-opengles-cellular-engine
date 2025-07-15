package com.calmperson.cellularengine.adapter;

public abstract class CoordinateAdapter {

    protected long pack(int x, int y) {
        if (x == Integer.MAX_VALUE || y == Integer.MAX_VALUE || x == Integer.MIN_VALUE || y == Integer.MIN_VALUE) {
            throw new IllegalArgumentException("Out of bounds.");
        }
        return ((long) x << 32) | (y & 0xFFFFFFFFL);
    }

    protected int getX(long value) {
        return (int) (value >> 32);
    }

    protected int getY(long value) {
        return (int) (value & 0xFFFFFFFFL);
    }

}
