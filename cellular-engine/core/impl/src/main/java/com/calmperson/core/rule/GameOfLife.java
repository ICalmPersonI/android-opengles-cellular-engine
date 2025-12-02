package com.calmperson.core.rule;

import com.calmperson.core.cellstate.CellStateTransitionTableImpl;
import com.calmperson.core.cellstate.ColorImpl;

public class GameOfLife extends CellStateTransitionTableImpl {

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

        super.cellStateRegistry.edit(0, ColorImpl.BLACK);
        super.cellStateRegistry.edit(1, ColorImpl.WHITE);
    }

}
