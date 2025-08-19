package com.calmperson.cellularengine.domain.engine;


public interface CandidateSelector {
    long[] getBuffer();
    int getBufferSize();
    void clear();
}
