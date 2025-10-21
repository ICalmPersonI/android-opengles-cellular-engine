package com.calmperson.cellularengine.domain.rule;

import com.badlogic.gdx.graphics.Color;

public class GameOfLife extends TransitionTable {

    public GameOfLife() {
        super.fillTable((
                nw, n, ne,
                w, self, e,
                sw, s, se
        ) -> {
            int sum = nw + n + ne + e + se + s + sw + w;
            if (self == 1) {
                if (sum == 2 || sum == 3) return 1;
                return 0;
            }

            if (self == 0) {
                if (sum == 3) return 1;
                return 0;
            }

            return self;
        });

        super.cellStateRegistry.edit(0, Color.DARK_GRAY);
        super.cellStateRegistry.edit(1, Color.LIGHT_GRAY);
    }

}
