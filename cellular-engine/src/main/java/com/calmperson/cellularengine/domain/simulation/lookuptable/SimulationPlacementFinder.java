package com.calmperson.cellularengine.domain.simulation.lookuptable;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE_LOG_2;
import static com.calmperson.cellularengine.domain.simulation.lookuptable.SimulationBoundsHelper.getBottomBound;
import static com.calmperson.cellularengine.domain.simulation.lookuptable.SimulationBoundsHelper.getEndBound;
import static com.calmperson.cellularengine.domain.simulation.lookuptable.SimulationBoundsHelper.getStartBound;
import static com.calmperson.cellularengine.domain.simulation.lookuptable.SimulationBoundsHelper.getTopBound;

import com.calmperson.cellularengine.domain.simulation.model.SimulationBounds;


class SimulationPlacementFinder {

    private static final int[][] SEARCH_DIRECTIONS = {
            {1, 0}, {-1, 0}, {0, 1}, {0, -1}
    };
    private static final int[][] offsets = { {0, 0}, {0, 0}, {0, 0}, {0, 0} };

    public static SimulationBounds findFreePosition(
            short simulationId,
            int centerX, int centerY, int width, int height,
            SimulationLookupTable table
    ) {
        offsets[0][0] = centerX; offsets[1][0] = centerY; offsets[2][0] = centerX; offsets[3][0] = centerY;
        offsets[0][1] = centerX; offsets[1][1] = centerY; offsets[2][1] = centerX; offsets[3][1] = centerY;

        while (true) {
            for (int i = 0; i < 4; i++) {
                int x = offsets[i][0] >> CHUNK_SIZE_LOG_2;
                int y = offsets[i][1] >> CHUNK_SIZE_LOG_2;

                SimulationBounds bounds = checkPosition(simulationId, x, y, width, height, table);
                if (bounds != null) return bounds;

                offsets[i][0] += SEARCH_DIRECTIONS[i][0];
                offsets[i][1] += SEARCH_DIRECTIONS[i][1];
            }
        }
    }

    private static SimulationBounds checkPosition(
            short simulationId,
            int x, int y, int width, int height,
            SimulationLookupTable table) {
        int startBound = getStartBound(x, width);
        int bottomBound = getBottomBound(y, height);
        int endBound = getEndBound(startBound, width);
        int topBound = getTopBound(bottomBound, height);

        if (!table.isOverlapping(simulationId, startBound, topBound, endBound, bottomBound)) {
            return new SimulationBounds(simulationId, x, y, startBound, topBound, endBound, bottomBound);
        }

        return null;
    }
}
