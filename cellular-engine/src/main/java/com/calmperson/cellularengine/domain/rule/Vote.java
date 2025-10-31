package com.calmperson.cellularengine.domain.rule;


import com.badlogic.gdx.graphics.Color;
import com.calmperson.cellularengine.domain.cellstate.CellStateTransitionTable;

public class Vote extends CellStateTransitionTable {

    public Vote() {
        super.fillTable((
                oldState,
                nw, n, ne,
                w, self, e,
                sw, s, se
        ) -> {
            int r = 0, sum = nw + n + ne + e + se + s + sw + w + self;
            switch (sum) {
                case 0:
                case 1:
                case 2:
                case 3:
                case 5:
                    r = 0;
                    break;

                case 4:
                case 6:
                case 7:
                case 8:
                case 9:
                    r = 1;
                    break;
            }
            int res = (self << 1) | r;
            return (byte) res;
        });

        super.cellStateRegistry.fillWithRandomColors();
        super.cellStateRegistry.edit(0, Color.BLACK);
    }

}
