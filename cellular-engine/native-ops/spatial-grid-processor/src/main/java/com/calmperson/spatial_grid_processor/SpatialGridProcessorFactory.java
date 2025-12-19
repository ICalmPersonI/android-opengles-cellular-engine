package com.calmperson.spatial_grid_processor;

public interface SpatialGridProcessorFactory {
    /**
     * Should be called only from the simulation thread.
     */
    SpatialGridProcessor create();
}
