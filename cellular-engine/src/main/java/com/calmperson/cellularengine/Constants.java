package com.calmperson.cellularengine;

public class Constants {

    public final static int TOTAL_CELLS = 70_000_000;
    public final static int CHUNK_SIZE = 128; // MAX = 256
    public final static int CHUNK_SIZE_LOG_2 = (int) (Math.log(CHUNK_SIZE) / Math.log(2));
    public final static int SPATIAL_GRID_SIZE = (int) Math.sqrt((double) TOTAL_CELLS / (CHUNK_SIZE * CHUNK_SIZE));
    public final static int GRID_HEIGHT = SPATIAL_GRID_SIZE * CHUNK_SIZE;
    public final static int GRID_WIDTH = SPATIAL_GRID_SIZE * CHUNK_SIZE;

    public final static int CELL_STATE_NUMBER = Byte.MAX_VALUE * 2; //254

    public final static byte DEAD_CELL = 0;
    public final static byte DEFAULT_CELL_STATE = 1;

}
