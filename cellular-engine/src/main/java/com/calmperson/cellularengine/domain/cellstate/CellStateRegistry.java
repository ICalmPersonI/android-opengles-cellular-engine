package com.calmperson.cellularengine.domain.cellstate;


import com.badlogic.gdx.graphics.Color;


public class CellStateRegistry {

    public static final int CELL_STATES_NUMBER = Byte.MAX_VALUE - 1;

    private static volatile CellState[] states = new CellState[CELL_STATES_NUMBER];

    static {
        states[0] = new CellState((byte) 0, Color.DARK_GRAY);
        states[1] = new CellState((byte) 1, Color.LIGHT_GRAY);
    }

    public static void edit(byte stateId, CellState cellState) {
        CellState[] clone = new CellState[CELL_STATES_NUMBER];
        for (int i = 0; i < CELL_STATES_NUMBER; i++) {
            clone[i] = states[i].copy();
        }
        clone[stateId] = cellState;
        states = clone;
    }

    public static Color getColor(byte stateId) {
        return states[stateId].getColor();
    }

}



