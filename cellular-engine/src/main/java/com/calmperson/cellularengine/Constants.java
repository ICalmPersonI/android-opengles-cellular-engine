package com.calmperson.cellularengine;

public class Constants {

    public final static int CHUNK_SIZE = 256; // MAX = 256, 32 (1024) is the best choice for L1 cache
    public final static int CHUNK_SIZE_LOG_2 = (int) (Math.log(CHUNK_SIZE) / Math.log(2));

    public final static int MIN_CHUNKS_X = (int) Math.ceil(Integer.MIN_VALUE / (double) CHUNK_SIZE);
    public final static int MAX_CHUNKS_X = (int) Math.ceil(Integer.MAX_VALUE / (double) CHUNK_SIZE);
    public final static int MIN_CHUNKS_Y = (int) Math.ceil(Integer.MIN_VALUE / (double) CHUNK_SIZE);
    public final static int MAX_CHUNKS_Y = (int) Math.ceil(Integer.MAX_VALUE / (double) CHUNK_SIZE);

}
