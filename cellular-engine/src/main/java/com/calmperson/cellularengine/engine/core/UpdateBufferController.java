package com.calmperson.cellularengine.engine.core;

import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;

public interface UpdateBufferController {
    void update();
    SpatialGrid getCurrentGen();
}
