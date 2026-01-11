package com.calmperson.impl.core.cell_state;

import static com.calmperson.api.core.Constants.CELL_STATES_NUMBER;

import com.calmperson.api.core.cell_state.CellStateRegistry;
import com.calmperson.api.gl.color.Color;

import org.jetbrains.annotations.NotNull;

import java.util.Arrays;


public class CellStateRegistryImpl implements CellStateRegistry {

    private static final int EMPTY_CELL_STATE_ID = 255;

    public static final byte DEFAULT_DEAD_CELL_STATE = 0;
    public static final byte EMPTY_CELL_STATE = (byte) EMPTY_CELL_STATE_ID;

    private volatile Color[] colors = new Color[CELL_STATES_NUMBER];

    public CellStateRegistryImpl() {
        Arrays.fill(colors, Color.BLACK);
        colors[EMPTY_CELL_STATE_ID] = Color.TRANSPARENT;
    }

    @Override
    public void edit(int stateId, Color color) {
        if (stateId == EMPTY_CELL_STATE_ID) return;

        Color[] clone = new Color[CELL_STATES_NUMBER];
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

            colors[i] = new Color(r, g, b, a);
        }
    }

    int[] rawColorsArr = new int[CELL_STATES_NUMBER];
    @Override
    public int @NotNull [] getRawColors() {
        for (int i = 0; i < CELL_STATES_NUMBER; i++) {
            rawColorsArr[i] = colors[i].toIntBits();
        }
        return rawColorsArr;
    }

    @Override
    public Color[] getColors() {
        return colors;
    }

}



