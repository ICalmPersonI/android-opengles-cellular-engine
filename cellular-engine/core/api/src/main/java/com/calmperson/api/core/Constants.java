package com.calmperson.api.core;

public class Constants {

    public static final int CELL_STATES_NUMBER = 256;

    public final static int CHUNK_SIZE = 256;
    public final static int CHUNK_SIZE_LOG2 = (int) (Math.log(CHUNK_SIZE) / Math.log(2));
    public final static int FLAT_CHUNK_SIZE = CHUNK_SIZE * CHUNK_SIZE;
    public final static int FLAT_CHUNK_SIZE_LOG2 = (int) (Math.log(FLAT_CHUNK_SIZE) / Math.log(2));

    public final static int MIN_CHUNKS_X = (int) Math.ceil(Integer.MIN_VALUE / (double) CHUNK_SIZE);
    public final static int MAX_CHUNKS_X = (int) Math.ceil(Integer.MAX_VALUE / (double) CHUNK_SIZE);
    public final static int MIN_CHUNKS_Y = (int) Math.ceil(Integer.MIN_VALUE / (double) CHUNK_SIZE);
    public final static int MAX_CHUNKS_Y = (int) Math.ceil(Integer.MAX_VALUE / (double) CHUNK_SIZE);

}
