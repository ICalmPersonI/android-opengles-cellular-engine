package com.calmperson.cellularengine.domain.triplebuffer

public interface Immutable {
    public fun copyFrom(mutable: Mutable)
}