package com.calmperson.cellularengine;

public class Constants {

    public final static int CHUNK_SIZE = 128; // MAX = 256
    public final static int CHUNK_SIZE_LOG_2 = (int) (Math.log(CHUNK_SIZE) / Math.log(2));

    public final static int MIN_CHUNKS_X = (int) Math.ceil(Integer.MIN_VALUE / (double) CHUNK_SIZE);
    public final static int MAX_CHUNKS_X = (int) Math.ceil(Integer.MAX_VALUE / (double) CHUNK_SIZE);
    public final static int MIN_CHUNKS_Y = (int) Math.ceil(Integer.MIN_VALUE / (double) CHUNK_SIZE);
    public final static int MAX_CHUNKS_Y = (int) Math.ceil(Integer.MAX_VALUE / (double) CHUNK_SIZE);

    public final static int CELL_STATES_NUMBER = Byte.MAX_VALUE * 2; //254

    public final static byte DEAD_CELL = 0;
    public final static byte DEFAULT_CELL_STATE = 1;

}
