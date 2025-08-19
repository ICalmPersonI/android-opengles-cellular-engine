package com.calmperson.cellularengine.domain.engine.line.rule;

import static com.calmperson.cellularengine.Constants.DEFAULT_CELL_STATE;

public class Rule30 extends LineRule {

    public Rule30() {
        condition[1][0][0] = DEFAULT_CELL_STATE;
        condition[0][1][1] = DEFAULT_CELL_STATE;
        condition[0][1][0] = DEFAULT_CELL_STATE;
        condition[0][0][1] = DEFAULT_CELL_STATE;
    }

}
