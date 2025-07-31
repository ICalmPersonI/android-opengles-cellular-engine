package com.calmperson.cellularengine.adapter;

public class RuleCellStateAdapter {

    private static final int SHIFT = 1 << 23; // 8_388_608

    public long pack(int x, int y, short state) {
        long lx = (x + SHIFT) & 0xFFFFFFL; // 24 bits
        long ly = (y + SHIFT) & 0xFFFFFFL; // 24 bits
        long lz = state & 0xFFFFL;         // 16 bits
        return (lx << 40) | (ly << 16) | lz;
    }

    public int getX(long value) {
        return (int) ((value >>> 40) - SHIFT);
    }

    public int getY(long value) {
        return (int) (((value >>> 16) & 0xFFFFFFL) - SHIFT);
    }

    public short getState(long value) {
        return (short) (value & 0xFFFFL);
    }
}

