package com.calmperson.cellularengine.data.celldataholder;

public interface CellDataHolder {
    long get(long key);
    long get(int x, int y);
    boolean contains(long key);
    boolean contains(int x, int y);
}
