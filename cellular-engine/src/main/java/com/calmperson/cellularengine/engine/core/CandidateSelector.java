package com.calmperson.cellularengine.engine.core;


public interface CandidateSelector {
    long[] getBuffer();
    int getBufferSize();
    void clear();
}
