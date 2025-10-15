package com.calmperson.cellularengine.domain.cellstate;

@FunctionalInterface
public interface CellStateTransitionFunction {
    byte apply(byte[][] neighbors);
}
