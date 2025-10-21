package com.calmperson.cellularengine.domain.cellstate;


import com.badlogic.gdx.graphics.Color;


public class CellStateRegistry {

    public static final int CELL_STATES_NUMBER = 256;

    private volatile CellState[] states = new CellState[CELL_STATES_NUMBER];

    public void edit(int stateId, Color color) {
        CellState[] clone = new CellState[CELL_STATES_NUMBER];
        for (int i = 0; i < CELL_STATES_NUMBER; i++) {
            if (states[i] == null) continue;
            clone[i] = states[i].copy();
        }
        clone[stateId] = new CellState((byte) stateId, color);
        states = clone;
    }

    public Color getColor(byte stateId) {
        return states[stateId].getColor();
    }

}



