package com.calmperson.cellularengine.domain.scene.aabbtree;

import com.calmperson.cellularengine.domain.shape.Rectangle;
import com.calmperson.cellularengine.domain.triplebuffer.Mutable;

import java.util.Arrays;
import java.util.List;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectArrayFIFOQueue;


public class DynamicAABBTree extends AABBTree implements Mutable {

    private final PlacementResolver placementResolver = new PlacementResolver();
    private int nextId = 0;

    public void insert(Rectangle object) {
        short objId = object.getId();
        if (lookup.containsKey(objId)) {
            remove(objId);
        }

        AABBTreeNode node = new AABBTreeNode();
        node.id = nextId++;
        node.box = new AABBTreeBox(
                object.getLeft(), object.getTop(),
                object.getRight(), object.getBottom()
        );
        node.object = object;

        lookup.put(object.getId(), node);

        insertLeaf(node);
    }

    public void resolveCollisionAndInsert(Rectangle object) {
        if (hasCollision(object)) {
            Rectangle resolved = placementResolver.resolve(object);
            insert(resolved);
            return;
        }
        insert(object);
    }

    public boolean update(short id, int left, int top, int right, int bottom) {
        AABBTreeNode node = lookup.get(id);
        if (node == null || node.object.compareBounds(left, top, right, bottom)) return false;

        remove(id);

        boolean hasCollision = hasCollision(left, top, right, bottom);
        if (!hasCollision) {
            node.box.update(left, top, right, bottom);
            node.object.update(left, top, right, bottom);
        }

        lookup.put(id, node);
        insertLeaf(node);

        return !hasCollision;
    }

    public boolean remove(short id) {
        AABBTreeNode node = lookup.remove(id);
        if (node == null) return false;

        removeNode(node);
        return true;
    }

    private void insertLeaf(AABBTreeNode node) {
        if (root == null) {
            root = node;
            return;
        }

        // looking for the best place
        AABBTreeNode best = root;
        while (!best.isLeaf()) {
            double costLeft = AABBTreeBox.perimeterOf(best.left.box, node.box);
            double costRight = AABBTreeBox.perimeterOf(best.right.box, node.box);
            best = (costLeft < costRight) ? best.left : best.right;
        }

        // create a new parent
        AABBTreeNode oldParent = best.parent;
        AABBTreeNode newParent = new AABBTreeNode();
        newParent.parent = oldParent;
        newParent.box = new AABBTreeBox(best.box, node.box);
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

    }

    private void removeNode(AABBTreeNode node) {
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

    private void fixUpwards(AABBTreeNode node) {
        while (node != null) {
            node.box.merge(node.left.box, node.right.box);
            node = node.parent;
        }
    }

    public class PlacementResolver {

        private final ObjectArrayFIFOQueue<int[]> deque = new ObjectArrayFIFOQueue<>();
        private final LongOpenHashSet visited = new LongOpenHashSet();

        private Rectangle resolve(Rectangle rectangle) {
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

                    List<Rectangle> area = get(left, bottom, right, top);
                    if (area.isEmpty()) {
                        rectangle.update(bounds[0], bounds[1], bounds[2], bounds[3]);
                        return rectangle;
                    } else {

                        for (int j = 0; j < area.size(); j++) {
                            Rectangle first = area.get(j);
                            deque.enqueue(new int[] { first.getLeft() - width - 1, top, first.getLeft() - 1, bottom });
                            deque.enqueue(new int[] { left, first.getTop() + height + 1, right, first.getTop() + 1 });
                            deque.enqueue(new int[] { first.getRight() + 1, top, first.getRight() + width + 1, bottom });
                            deque.enqueue(new int[] { left, first.getBottom() - 1, right,first.getBottom() - height - 1 });
                        }

                    }
                }
            }

            return rectangle;
        }

    }

}
