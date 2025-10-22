package com.calmperson.cellularengine.domain.cellstate;

import static com.calmperson.cellularengine.domain.cellstate.CellStateRegistry.CELL_STATES_NUMBER;

import com.calmperson.cellularengine.domain.rule.EightBitRuleFunction;

public abstract class CellStateTransitionTable {

    protected final CellStateRegistry cellStateRegistry = new CellStateRegistry();

    private final byte[][] table = new byte[CELL_STATES_NUMBER][CELL_STATES_NUMBER];

    protected void fillTable(EightBitRuleFunction function) {
        for (int oldState = 0; oldState < CELL_STATES_NUMBER; oldState++) {
            int self = oldState & 1;
            for (int neighbors = 0; neighbors < CELL_STATES_NUMBER; neighbors++) {
                int nw =   (neighbors) & 1;
                int n  =   (neighbors >> 1) & 1;
                int ne =   (neighbors >> 2) & 1;
                int w  =   (neighbors >> 3) & 1;
                int e  =   (neighbors >> 4) & 1;
                int sw =   (neighbors >> 5) & 1;
                int s  =   (neighbors >> 6) & 1;
                int se =   (neighbors >> 7) & 1;
                table[oldState][neighbors] = function.nextState(oldState, nw, n, ne, w, self, e, sw, s, se);
            }
        }
    }

    public final byte nextState(
            byte nw, byte n, byte ne,
            byte w, byte self, byte e,
            byte sw, byte s, byte se
    ) {
        int result =       (0) | (nw & 1);
        result = (result << 1) | (n & 1);
        result = (result << 1) | (ne & 1);

        result = (result << 1) | (w & 1);
        result = (result << 1) | (e & 1);

        result = (result << 1) | (sw & 1);
        result = (result << 1) | (s & 1);
        result = (result << 1) | (se & 1);

        return table[self & 0xFF][result & 0xFF];
    }

    public final CellStateRegistry getCellStateRegistry() {
        return cellStateRegistry;
    }
}
