package com.calmperson.cellularengine.domain.rule;

@FunctionalInterface
public interface FillTransitionTableFunction {
    int fill(int nw, int n, int ne,
              int w, int self, int e,
              int sw, int s  , int se
    );
}
