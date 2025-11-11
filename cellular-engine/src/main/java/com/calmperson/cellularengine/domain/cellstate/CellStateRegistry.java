package com.calmperson.cellularengine.domain.cellstate;


import com.badlogic.gdx.graphics.Color;

import java.util.Arrays;


public class CellStateRegistry {

    public static final int CELL_STATES_NUMBER = 256;

    private volatile Color[] colors = new Color[CELL_STATES_NUMBER];

    public CellStateRegistry() {
        Arrays.fill(colors, Color.BLACK);
    }

    public void edit(int stateId, Color color) {
        Color[] clone = new Color[CELL_STATES_NUMBER];
        for (int i = 0; i < CELL_STATES_NUMBER; i++) {
            clone[i] = colors[i].cpy();
        }
        clone[stateId] = color;
        colors = clone;
    }

    public void fillWithRandomColors() {
        for (int i = 0; i < CELL_STATES_NUMBER; i++) {
            float t = (float) i / (CELL_STATES_NUMBER - 1);
            float r = 0f;
            float g = 0.4f + t * 0.6f;
            float b = 1.0f - t * 0.4f;

            float desaturation = 0.5f;
            r = r * (1 - desaturation) + 0.5f * desaturation;
            g = g * (1 - desaturation) + 0.5f * desaturation;
            b = b * (1 - desaturation) + 0.5f * desaturation;
            float a = 1f;

            colors[i] = new Color(r, g, b, 1f);
        }
    }

    public Color[] getColors() {
        return colors;
    }
}



