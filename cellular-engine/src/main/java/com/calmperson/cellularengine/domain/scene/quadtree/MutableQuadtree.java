package com.calmperson.cellularengine.domain.scene.quadtree;



import static java.lang.Math.max;

import com.calmperson.cellularengine.domain.triplebuffer.Mutable;

import java.util.Arrays;
import java.util.List;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectArrayFIFOQueue;

public class MutableQuadtree extends Quadtree implements Mutable {

    private static final String TAG = MutableQuadtree.class.getSimpleName();

    private final PlacementResolver placementResolver = new PlacementResolver();;

    private final int maxDepth;

    public MutableQuadtree() {
        this.maxDepth = 5;
        this.root = new QuadtreeNode(0, 20, 20, 0);
    }

    public MutableQuadtree(int maxDepth) {
        this.maxDepth = max(0, maxDepth);
        this.root = new QuadtreeNode(0, 20, 20, 0);
    }

    public MutableQuadtree(int left, int top, int right, int bottom, int maxDepth) {
        this.maxDepth = max(0, maxDepth);
        this.root = new QuadtreeNode(left, top, right, bottom);
    }

    public void add(Rectangle rectangle) {
        if (!rectangle.fitsInside(root) || rectangle.getWidth() > root.getWidth() || rectangle.getHeight() > root.getHeight()) {
            expand(rectangle.getLeft(), rectangle.getTop(), rectangle.getRight(), rectangle.getBottom());
        }

        insert(root, rectangle, 0);
    }

    public boolean remove(Rectangle rectangle) {
        return remove(root, rectangle);
    }

    public Rectangle resolveCollision(Rectangle rectangle, int leftMargin, int topMargin, int rightMargin, int bottomMargin) {
        return placementResolver.resolveCollision(rectangle, leftMargin, topMargin, rightMargin, bottomMargin);
    }

    private boolean remove(QuadtreeNode node, Rectangle rectangle) {
        if (node.remove(rectangle)) return true;

        if (node.children[0] == null) return false;

        for (int i = 0; i < 4; i++) {
            if (node.children[i].contains(rectangle)) {
                if (remove(node.children[i], rectangle)) return true;
            }
        }

        return false;
    }

    private void insert(QuadtreeNode node, Rectangle rectangle, int depth) {
        if (node.children[0] == null) {
            node.split();
            if (depth >= maxDepth) {
                node.add(rectangle);
                return;
            }
        }

        if (rectangle.fitsInside(node.children[0])) insert(node.children[0], rectangle, depth + 1);
        else if (rectangle.fitsInside(node.children[1])) insert(node.children[1], rectangle, depth + 1);
        else if (rectangle.fitsInside(node.children[2])) insert(node.children[2], rectangle, depth + 1);
        else if (rectangle.fitsInside(node.children[3])) insert(node.children[3], rectangle, depth + 1);
        else node.add(rectangle);
    }

    private void expand(int recLeft, int rectTop, int recRight, int recBottom) {
        QuadtreeNode oldRoot = root;

        int left = Math.min(root.getLeft(), recLeft);
        int top = max(root.getTop(), rectTop);
        int right = max(root.getRight(), recRight);
        int bottom = Math.min(root.getBottom(), recBottom);

        float centerX = (left + right) / 2.0f;
        float centerY = (top + bottom) / 2.0f;

        // Optimize x-dimension if old root would overlap centerX
        if (oldRoot.getLeft() < centerX && oldRoot.getRight() > centerX) {
            float deltaLeft = 2 * (centerX - oldRoot.getLeft());  // Expand left to shift centerX left
            float deltaRight = 2 * (oldRoot.getRight() - centerX);  // Expand right to shift centerX right
            if (deltaLeft <= deltaRight) {
                left -= (int) Math.ceil(deltaLeft);
            } else {
                right += (int) Math.ceil(deltaRight);
            }
        }

        // Optimize y-dimension if old root would overlap centerY
        if (oldRoot.getBottom() < centerY && oldRoot.getTop() > centerY) {
            float deltaDown = 2 * (centerY - oldRoot.getBottom());  // Expand down (decrease bottom) to shift centerY down
            float deltaUp = 2 * (oldRoot.getTop() - centerY);  // Expand up (increase top) to shift centerY up
            if (deltaDown <= deltaUp) {
                bottom -= (int) Math.ceil(deltaDown);
            } else {
                top += (int) Math.ceil(deltaUp);
            }
        }


        List<Rectangle> rectangles = getAll();
        root = new QuadtreeNode(left, top, right, bottom);
        rebuildTree(rectangles);
    }

    private void rebuildTree(List<Rectangle> rectangles) {
        for (int i = 0; i < rectangles.size(); i++) {
            insert(root, rectangles.get(i), 0);
        }
    }

    private class PlacementResolver {

        private final ObjectArrayFIFOQueue<int[]> deque = new ObjectArrayFIFOQueue<>();
        private final LongOpenHashSet visited = new LongOpenHashSet();

        private Rectangle resolveCollision(Rectangle rectangle, int leftMargin, int topMargin, int rightMargin, int bottomMargin) {
            int width = rectangle.getWidth() - 1;
            int height = rectangle.getHeight() - 1;

            visited.clear();
            deque.clear();
            deque.enqueue(new int[] { rectangle.getLeft(), rectangle.getTop(), rectangle.getRight(), rectangle.getBottom() });

            while (!deque.isEmpty()) {
                int size = deque.size();
                for (int i = 0; i < size; i++) {
                    int[] bounds = deque.dequeue();
                    long hash = Arrays.hashCode(bounds);
                    if (visited.contains(hash)) continue;
                    visited.add(hash);

                    int left = bounds[0]; int top = bounds[1]; int right = bounds[2]; int bottom = bounds[3];

                    List<Rectangle> rectangles = get(
                            left - leftMargin, bottom - bottomMargin,
                            right + rightMargin, top + topMargin
                    );
                    if (rectangles.isEmpty()) {
                        rectangle.update(bounds[0], bounds[1], bounds[2], bounds[3]);
                        return rectangle;
                    } else {

                        for (int j = 0; j < rectangles.size(); j++) {
                            Rectangle first = rectangles.get(j);
                            deque.enqueue(new int[] { first.getLeft() - width - leftMargin - 1, top, first.getLeft() - leftMargin - 1, bottom });
                            deque.enqueue(new int[] { left, first.getTop() + height + topMargin + 1, right, first.getTop() + topMargin + 1 });
                            deque.enqueue(new int[] { first.getRight() + rightMargin + 1, top, first.getRight() + width + rightMargin + 1, bottom });
                            deque.enqueue(new int[] { left, first.getBottom() - bottomMargin - 1, right,first.getBottom() - height - bottomMargin - 1 });
                        }

                    }
                }
            }

            return null;
        }

    }

}
