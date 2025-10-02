package com.calmperson.cellularengine.data.repository;

import static com.calmperson.cellularengine.Constants.CELL_STATES_NUMBER;
import static com.calmperson.cellularengine.Constants.DEFAULT_CELL_STATE;

import com.badlogic.gdx.graphics.Color;
import com.calmperson.cellularengine.data.model.CellState;

public class CellStateRepository {

    public static final CellState[] STATES = new CellState[CELL_STATES_NUMBER];

    static {
        STATES[DEFAULT_CELL_STATE] = new CellState(Color.GRAY);
    }
}
