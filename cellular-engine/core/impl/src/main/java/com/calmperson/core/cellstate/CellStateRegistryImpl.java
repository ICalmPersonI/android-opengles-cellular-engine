package com.calmperson.core.cellstate;

import static com.calmperson.api.Constants.CELL_STATES_NUMBER;

import com.calmperson.api.cellstate.CellStateRegistry;
import com.calmperson.api.cellstate.Color;

import java.util.Arrays;


public class CellStateRegistryImpl implements CellStateRegistry {

    private static final int EMPTY_CELL_STATE_ID = 255;

    public static final byte DEFAULT_DEAD_CELL_STATE = 0;
    public static final byte EMPTY_CELL_STATE = (byte) EMPTY_CELL_STATE_ID;

    private volatile Color[] colors = new ColorImpl[CELL_STATES_NUMBER];

    public CellStateRegistryImpl() {
        Arrays.fill(colors, ColorImpl.BLACK);
        colors[EMPTY_CELL_STATE_ID] = ColorImpl.TRANSPARENT;
    }

    @Override
    public void edit(int stateId, Color color) {
        if (stateId == EMPTY_CELL_STATE_ID) return;

        Color[] clone = new ColorImpl[CELL_STATES_NUMBER];
        for (int i = 0; i < CELL_STATES_NUMBER; i++) {
            clone[i] = colors[i].cpy();
        }
        clone[stateId] = color;
        colors = clone;
    }

    @Override
    public void fillWithRandomColors() {
        for (int i = 0; i < CELL_STATES_NUMBER - 1; i++) {
            float t = (float) i / (CELL_STATES_NUMBER - 1);
            float r = 0f;
            float g = 0.4f + t * 0.6f;
            float b = 1.0f - t * 0.4f;

            float desaturation = 0.5f;
            r = r * (1 - desaturation) + 0.5f * desaturation;
            g = g * (1 - desaturation) + 0.5f * desaturation;
            b = b * (1 - desaturation) + 0.5f * desaturation;
            float a = 1f;

            colors[i] = new ColorImpl(r, g, b, a);
        }
    }

    @Override
    public Color[] getColors() {
        return colors;
    }

}



