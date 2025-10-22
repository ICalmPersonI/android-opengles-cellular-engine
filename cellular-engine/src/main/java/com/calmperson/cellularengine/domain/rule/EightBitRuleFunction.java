package com.calmperson.cellularengine.domain.rule;

@FunctionalInterface
public interface EightBitRuleFunction {
    byte nextState(
            int oldState,
            int nw, int n,    int ne,
            int w,  int self, int e,
            int sw, int s  ,  int se
    );
}
