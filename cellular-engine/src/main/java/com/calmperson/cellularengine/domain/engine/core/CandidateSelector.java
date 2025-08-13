package com.calmperson.cellularengine.domain.engine.core;


public interface CandidateSelector {
    long[] getBuffer();
    int getBufferSize();
    void clear();
}
