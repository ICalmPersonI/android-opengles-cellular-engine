package com.calmperson.cellularengine.engine.grid.neighborhood;

import static com.calmperson.cellularengine.adapter.CoordinateAdapter.getX;
import static com.calmperson.cellularengine.adapter.CoordinateAdapter.getY;

import java.util.List;

public class Neighborhood {

    public static final int MAX_RADIUS = 24;
    public static final int MIN_RADIUS = 1;

    private final boolean[][] neighborhoodPattern;
    private final int radius;

    /**
     * @param radius The radius of the neighborhood (must be between {@link #MIN_RADIUS} and {@link #MAX_RADIUS}).
     * @param points List of points defining the neighborhood pattern, encoded as long values.
     * @throws IllegalArgumentException if radius is out of bounds.
     */
    public Neighborhood(int radius, List<Long> points) {
        if (radius > MAX_RADIUS || radius < MIN_RADIUS) {
            throw new IllegalArgumentException(
                    "Out of bounds! Radius must be between " + MIN_RADIUS + " and " + MAX_RADIUS + "."
            );
        }
        this.radius = radius;
        this.neighborhoodPattern = new boolean[radius * 2 + 1][radius * 2 + 1];
        for (Long point : points) {
            int x = getX(point);
            int y = getY(point);
            if (x < 0 || x >= radius * 2 + 1 || y < 0 || y >= radius * 2 + 1) {
                throw new IllegalArgumentException("Point coordinates (" + x + ", " + y + ") are out of bounds for radius " + radius);
            }
            neighborhoodPattern[x][y] = true;
        }
    }

    public final boolean isNeighbor(int dx, int dy) {
        return neighborhoodPattern[dx + radius][dy + radius];
    }

    public final int getRadius() {
        return radius;
    }
}