package com.calmperson.cellularengine.rule

import it.unimi.dsi.fastutil.longs.LongOpenHashBigSet

public class RuleBuffer(
    candidatesBufferSize: Int
) {

    private val candidatesBuffers = List(candidatesBufferSize) { LongOpenHashBigSet() }

    public fun getCandidatesBuffer(index: Int): LongOpenHashBigSet {
        return candidatesBuffers[index]
    }

    public fun clear() {
        candidatesBuffers.forEach(LongOpenHashBigSet::clear)
    }

}