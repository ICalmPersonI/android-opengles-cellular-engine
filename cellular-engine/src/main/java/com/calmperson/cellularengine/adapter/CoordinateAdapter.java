package com.calmperson.cellularengine.adapter;

public class CoordinateAdapter {

    private static final int SHIFT = 1 << 31;

    public static long pack(int x, int y) {
        long ux = x + SHIFT;
        long uy = y + SHIFT;
        return (ux << 32) | (uy & 0xFFFFFFFFL);
    }

    public static int getX(long value) {
        return (int) ((value >>> 32) - SHIFT);
    }

    public static int getY(long value) {
        return (int) ((value & 0xFFFFFFFFL) - SHIFT);
    }
}