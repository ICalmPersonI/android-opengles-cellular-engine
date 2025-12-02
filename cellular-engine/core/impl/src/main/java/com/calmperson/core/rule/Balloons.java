package com.calmperson.core.rule;

import com.calmperson.core.cellstate.CellStateTransitionTableImpl;
import com.calmperson.core.cellstate.ColorImpl;

public class Balloons extends CellStateTransitionTableImpl {

    public Balloons() {
        super.fillTable((
                oldState,
                nw, n, ne,
                w, self, e,
                sw, s, se
        ) -> {
            var ruleTable = new int[] {
                    /*                      EightSum
                                 0   1   2   3   4   5   6   7   8 */
                    /* State */
                    /* 0 */        0, 0, 15, 0, 0, 0, 5, 0, 0,
                    /* 1 */        0, 0, 0, 0, 0, 0, 0, 0, 0,
                    /* 2 */        0, 0, 0, 0, 0, 0, 0, 0, 0,
                    /* 3 */        0, 0, 0, 0, 0, 0, 0, 0, 0,
                    /* 4 */        4, 4, 8, 4, 4, 4, 4, 4, 4,
                    /* 5 */        5, 5, 5, 5, 5, 7, 7, 9, 11,
                    /* 6 */        2, 2, 2, 2, 2, 2, 2, 2, 2,
                    /* 7 */        5, 5, 5, 5, 5, 13, 13, 9, 11,
                    /* 8 */        8, 8, 10, 8, 8, 8, 8, 8, 8,
                    /* 9 */        2, 2, 2, 2, 2, 9, 13, 9, 11,
                    /* 10 */       10, 10, 0, 10, 10, 10, 10, 10, 10,
                    /* 11 */       14, 14, 14, 14, 14, 14, 14, 14, 11,
                    /* 12 */       12, 12, 4, 12, 12, 12, 12, 12, 12,
                    /* 13 */        6, 6, 6, 6, 13, 13, 13, 9, 11,
                    /* 14 */       14, 14, 14, 12, 14, 14, 14, 14, 14,
                    /* 15 */        2, 2, 2, 2, 2, 2, 2, 2, 2,
            };

            var eightSum = nw + n + ne + e + se + s + sw + w;

            return (byte) ruleTable[(9 * (oldState & 15)) + eightSum];
        });

        super.cellStateRegistry.edit(0, ColorImpl.DARK_GRAY);
        super.cellStateRegistry.edit(1, ColorImpl.LIGHT_GRAY);
        super.cellStateRegistry.edit(2, ColorImpl.RED);
        super.cellStateRegistry.edit(3, ColorImpl.WHITE);
        super.cellStateRegistry.edit(4, ColorImpl.BLUE);
        super.cellStateRegistry.edit(5, ColorImpl.BROWN);
        super.cellStateRegistry.edit(6, ColorImpl.FIREBRICK);
        super.cellStateRegistry.edit(7, ColorImpl.CHARTREUSE);
        super.cellStateRegistry.edit(8, ColorImpl.SLATE);
        super.cellStateRegistry.edit(9, ColorImpl.CORAL);
        super.cellStateRegistry.edit(10, ColorImpl.SCARLET);
        super.cellStateRegistry.edit(11, ColorImpl.LIME);
        super.cellStateRegistry.edit(12, ColorImpl.GRAY);
        super.cellStateRegistry.edit(13, ColorImpl.TAN);
        super.cellStateRegistry.edit(14, ColorImpl.BLUE);
        super.cellStateRegistry.edit(15, ColorImpl.TEAL);
    }

}
