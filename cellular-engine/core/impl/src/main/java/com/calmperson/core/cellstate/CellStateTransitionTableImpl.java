package com.calmperson.core.cellstate;

import static com.calmperson.api.Constants.CELL_STATES_NUMBER;

import com.calmperson.api.cellstate.CellStateRegistry;
import com.calmperson.api.cellstate.CellStateTransitionTable;
import com.calmperson.core.rule.EightBitRuleFunction;

import java.nio.ByteBuffer;

public abstract class CellStateTransitionTableImpl implements CellStateTransitionTable {

    protected final CellStateRegistryImpl cellStateRegistry = new CellStateRegistryImpl();

    private final ByteBuffer table = ByteBuffer.allocateDirect(CELL_STATES_NUMBER * CELL_STATES_NUMBER);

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
                int index = (oldState << 8) | neighbors;
                table.put(index, function.nextState(oldState, nw, n, ne, w, self, e, sw, s, se));
            }
        }
    }

    @Override
    public final ByteBuffer getTable() {
        return table;
    }

    @Override
    public final CellStateRegistry getCellStateRegistry() {
        return cellStateRegistry;
    }
}
