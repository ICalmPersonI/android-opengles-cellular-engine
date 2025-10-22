package com.calmperson.cellularengine.domain.cellstate;


import com.badlogic.gdx.graphics.Color;

import kotlin.random.Random;


public class CellStateRegistry {

    public static final int CELL_STATES_NUMBER = 256;
    public static final Color COLOR_DEFAULT = Color.WHITE;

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
        CellState state = states[stateId & 0xFF];
        if (state == null) return COLOR_DEFAULT;
        return state.getColor();
    }

    public void fillWithRandomColors() {
        for (int i = 0; i < CELL_STATES_NUMBER; i++) {
            Color color = new Color(Color.rgb888(
                    (float) Random.Default.nextInt(50, 100) / 100,
                    (float) Random.Default.nextInt(50, 100) / 100,
                    (float) Random.Default.nextInt(50, 100) / 100
            ));
            states[i] = new CellState((byte) i, color);
        }
    }

}



