package com.calmperson.cellularengine.engine.line.rule;

import static com.calmperson.cellularengine.Constants.DEFAULT_CELL_STATE;

import com.calmperson.cellularengine.engine.core.UpdateBuffer;

public class Rule184 extends LineRule {

    public Rule184(UpdateBuffer buffer) {
        super(buffer);
        condition[1][1][1] = DEFAULT_CELL_STATE;
        condition[1][0][1] = DEFAULT_CELL_STATE;
        condition[1][0][0] = DEFAULT_CELL_STATE;
        condition[0][1][1] = DEFAULT_CELL_STATE;
    }

}
