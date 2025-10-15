package com.calmperson.cellularengine.domain.rule;

@FunctionalInterface
public interface RuleFunction {
    byte apply(byte[][] neighbors);
}
