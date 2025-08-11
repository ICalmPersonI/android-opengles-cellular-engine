package com.calmperson.cellularengine;

public class Constants {

    public final static int CHUNK_SIZE = 128; // MAX = 256
    public final static int CHUNK_SIZE_LOG_2 = (int) (Math.log(CHUNK_SIZE) / Math.log(2));

    public final static int CELL_STATE_NUMBER = Byte.MAX_VALUE * 2; //254

    public final static byte DEAD_CELL = 0;
    public final static byte DEFAULT_CELL_STATE = 1;

}
