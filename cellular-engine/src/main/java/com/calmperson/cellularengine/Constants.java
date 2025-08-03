package com.calmperson.cellularengine;

public class Constants {

    public final static int TOTAL_CELLS = 50_000_000;
    public final static int CHUNK_SIZE = 128; // MAX = 256
    public final static int SPATIAL_GRID_SIZE = (int) Math.sqrt((double) TOTAL_CELLS / (CHUNK_SIZE * CHUNK_SIZE));
    public final static short CELL_STATE_NUMBER = Short.MAX_VALUE - 1;

    public final static short DEAD_CELL = 0;
    public final static short DEFAULT_CELL_STATE = 1;

}
