package com.calmperson.cellularengine.rule.ruleexecutor;

import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.rule.candidateselector.CandidateSelector;
import com.calmperson.cellularengine.rule.model.Rule;

public interface RuleExecutor {
    void executeIntraChunks(Rule rule, SpatialGrid grid, CandidateSelector selector, int start, int end, int step);
    void executeChunkBoundary(Rule rule, SpatialGrid grid, CandidateSelector selector, int start, int end);
}
