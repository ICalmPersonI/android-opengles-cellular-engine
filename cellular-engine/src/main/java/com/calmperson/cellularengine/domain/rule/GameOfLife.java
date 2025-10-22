package com.calmperson.cellularengine.domain.rule;

import com.badlogic.gdx.graphics.Color;
import com.calmperson.cellularengine.domain.cellstate.CellStateTransitionTable;

public class GameOfLife extends CellStateTransitionTable {

    public GameOfLife() {
        super.fillTable((
                oldState,
                nw, n, ne,
                w, self, e,
                sw, s, se
        ) -> {
            int sum = nw + n + ne + e + se + s + sw + w;
            if (oldState == 1) {
                if (sum == 2 || sum == 3) return (byte) 1;
                return (byte) 0;
            }

            if (oldState == 0) {
                if (sum == 3) return (byte) 1;
                return (byte) 0;
            }

            return (byte) self;
        });

        super.cellStateRegistry.edit(0, Color.DARK_GRAY);
        super.cellStateRegistry.edit(1, Color.LIGHT_GRAY);
    }

}
