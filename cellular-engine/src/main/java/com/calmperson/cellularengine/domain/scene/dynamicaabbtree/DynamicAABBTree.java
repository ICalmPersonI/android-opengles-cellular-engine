package com.calmperson.cellularengine.domain.scene.dynamicaabbtree;

import com.calmperson.cellularengine.domain.shape.Rectangle;
import com.calmperson.cellularengine.domain.triplebuffer.Mutable;

import java.util.Arrays;
import java.util.List;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectArrayFIFOQueue;


public class DynamicAABBTree extends StaticAABBTree implements Mutable {

    private static final int MARGIN = 2;

    private final PlacementResolver placementResolver = new PlacementResolver();
    private final Int2ObjectMap<AABBTreeNode> lookup = new Int2ObjectOpenHashMap<>();
    private int nextId = 0;

    public Rectangle resolveCollision(Rectangle rectangle, int margin) {
        return placementResolver.resolveCollision(rectangle, margin);
    }

    public boolean insert(Rectangle rectangle) {
        AABBTreeNode node = new AABBTreeNode();
        node.id = nextId++;
        node.box = new AABBBox(
                rectangle.getLeft(), rectangle.getTop(),
                rectangle.getRight(), rectangle.getBottom(),
                MARGIN
        );
        node.object = rectangle;

        lookup.put(rectangle.getId(), node);

        return insertLeaf(node);
    }

    public boolean remove(Rectangle rectangle) {
        AABBTreeNode node = lookup.get(rectangle.getId());
        if (node == null) return false;

        remove(node);
        lookup.remove(rectangle.getId());
        return true;
    }

    public boolean move(Rectangle rectangle) {
        AABBTreeNode node = lookup.get(rectangle.getId());
        if (node == null) return false;

        if (node.box.enclosesWithMargin(rectangle)) {
            return true;
        }

        remove(node);

        boolean inserted = insert(rectangle);
        if (!inserted) {
            // rollback
            lookup.put(node.object.getId(), node);
            insertLeaf(node);
            return false;
        }

        return true;
    }

    private void remove(AABBTreeNode node) {
        if (node == root) {
            root = null;
            return;
        }

        if (node.parent == null) {
            throw new IllegalStateException("Cannot remove a node with no parent");
        }

        AABBTreeNode parent = node.parent;
        AABBTreeNode grandParent = parent.parent;
        AABBTreeNode sibling = (parent.left == node) ? parent.right : parent.left;

        if (grandParent != null) {
            if (grandParent.left == parent) grandParent.left = sibling;
            else grandParent.right = sibling;
            sibling.parent = grandParent;
            fixUpwards(grandParent);
        } else {
            root = sibling;
            sibling.parent = null;
        }
    }

    private boolean insertLeaf(AABBTreeNode node) {
        if (root == null) {
            root = node;
            return true;
        }

        if (hasCollision(root, node.box)) {
            return false;
        }

        // looking for best place
        AABBTreeNode best = root;
        while (!best.isLeaf()) {
            double costLeft = AABBBox.merge(best.left.box, node.box).perimeter();
            double costRight = AABBBox.merge(best.right.box, node.box).perimeter();
            best = (costLeft < costRight) ? best.left : best.right;
        }

        // create new parent
        AABBTreeNode oldParent = best.parent;
        AABBTreeNode newParent = new AABBTreeNode();
        newParent.parent = oldParent;
        newParent.box = AABBBox.merge(best.box, node.box);
        newParent.left = best;
        newParent.right = node;
        best.parent = newParent;
        node.parent = newParent;

        if (oldParent == null) {
            root = newParent;
        } else {
            if (oldParent.left == best) oldParent.left = newParent;
            else oldParent.right = newParent;
            fixUpwards(oldParent);
        }

        return true;
    }

    private void fixUpwards(AABBTreeNode node) {
        while (node != null) {
            node.box = AABBBox.merge(node.left.box, node.right.box);
            node = node.parent;
        }
    }

    private class PlacementResolver {

        private final ObjectArrayFIFOQueue<int[]> deque = new ObjectArrayFIFOQueue<>();
        private final LongOpenHashSet visited = new LongOpenHashSet();

        private Rectangle resolveCollision(Rectangle rectangle, int margin) {
            int width = rectangle.getWidth();
            int height = rectangle.getHeight();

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
                            left - margin, bottom - margin,
                            right + margin, top + margin
                    );
                    if (rectangles.isEmpty()) {
                        rectangle.update(bounds[0], bounds[1], bounds[2], bounds[3]);
                        return rectangle;
                    } else {

                        for (int j = 0; j < rectangles.size(); j++) {
                            Rectangle first = rectangles.get(j);
                            deque.enqueue(new int[] { first.getLeft() - width - margin - 1, top, first.getLeft() - margin - 1, bottom });
                            deque.enqueue(new int[] { left, first.getTop() + height + margin + 1, right, first.getTop() + margin + 1 });
                            deque.enqueue(new int[] { first.getRight() + margin + 1, top, first.getRight() + width + margin + 1, bottom });
                            deque.enqueue(new int[] { left, first.getBottom() - margin - 1, right,first.getBottom() - height - margin - 1 });
                        }

                    }
                }
            }

            return null;
        }

    }

}
