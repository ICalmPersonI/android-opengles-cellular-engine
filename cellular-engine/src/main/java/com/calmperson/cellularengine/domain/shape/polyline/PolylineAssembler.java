package com.calmperson.cellularengine.domain.shape.polyline;

import static com.calmperson.cellularengine.adapter.CoordinateAdapter.getX;
import static com.calmperson.cellularengine.adapter.CoordinateAdapter.getY;

import static java.lang.Math.max;
import static java.lang.Math.min;

import com.calmperson.cellularengine.domain.shape.polyline.Polyline.Segment.SegmentType;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;

public class PolylineAssembler {

    private enum Direction { UP, DOWN, LEFT, RIGHT }

    private final ObjectArrayList<Polyline.Segment> raw = new ObjectArrayList<>();

    public Polyline assemble(long id, LongArrayList points) {
        int m = points.size();
        if (m < 2) return null;

        raw.clear();

        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;

        for (int i = 1; i < m - 1; i++) {
            int prevX = getX(points.getLong(i - 1));
            int prevY = getY(points.getLong(i - 1));
            int currX = getX(points.getLong(i));
            int currY = getY(points.getLong(i));
            int nextX = getX(points.getLong(i + 1));
            int nextY = getY(points.getLong(i + 1));

            minX = min(currX, minX);
            minY = min(currY, minY);
            maxX = max(currX, maxX);
            maxY = max(currY, maxY);

            Direction currentDirection = determineDirection(prevX, prevY, currX, currY);
            Direction newDirection = determineDirection(currX, currY, nextX, nextY);

            SegmentType segmentType = determineSegmentType(currentDirection, newDirection);
            if (segmentType == null) continue;

            raw.add(new Polyline.Segment(currX, currY, currX, currY, segmentType));
        }

        int n = raw.size();
        ObjectArrayList<Polyline.Segment> result = new ObjectArrayList<>();

        Polyline.Segment start = raw.get(0);
        Polyline.Segment prev = raw.get(0);
        for (int i = 1; i < n; i++) {
            Polyline.Segment curr = raw.get(i);
            if (prev.getType() != curr.getType()) {
                result.add(new Polyline.Segment(
                        start.getStartX(), start.getStartY(),
                        prev.getEndX(), prev.getEndY(),
                        prev.getType())
                );
                start = curr;
            }
            prev = curr;
        }

        result.add(new Polyline.Segment(
                start.getStartX(), start.getStartY(),
                prev.getEndX(), prev.getEndY(),
                prev.getType())
        );

        return Polyline.Companion.of(id, result, minX, minY, maxX, maxY);
    }

    private Direction determineDirection(int x1, int y1, int x2, int y2) {
        if (x2 > x1) return Direction.RIGHT;
        else if (x2 < x1) return Direction.LEFT;
        else if (y2 < y1) return Direction.DOWN;
        else return Direction.UP;
    }

    private SegmentType determineSegmentType(Direction currentDir, Direction newDir) {
        if (currentDir == newDir) return isVertical(currentDir) ? SegmentType.LINE_VERTICAL : SegmentType.LINE_HORIZONTAL;

        if (currentDir == Direction.UP && newDir == Direction.RIGHT) return SegmentType.ARC_BOTTOM_RIGHT;
        if (currentDir == Direction.UP && newDir == Direction.LEFT) return SegmentType.ARC_BOTTOM_LEFT;

        if (currentDir == Direction.DOWN && newDir == Direction.RIGHT) return SegmentType.ARC_TOP_RIGHT;
        if (currentDir == Direction.DOWN && newDir == Direction.LEFT) return SegmentType.ARC_TOP_LEFT;

        if (currentDir == Direction.LEFT && newDir == Direction.UP) return SegmentType.ARC_TOP_RIGHT;
        if (currentDir == Direction.LEFT && newDir == Direction.DOWN) return SegmentType.ARC_BOTTOM_RIGHT;

        if (currentDir == Direction.RIGHT && newDir == Direction.UP) return SegmentType.ARC_TOP_LEFT;
        if (currentDir == Direction.RIGHT && newDir == Direction.DOWN) return SegmentType.ARC_BOTTOM_LEFT;

        return null;
    }

    private boolean isVertical(Direction direction) {
        return direction == Direction.UP || direction == Direction.DOWN;
    }
}
