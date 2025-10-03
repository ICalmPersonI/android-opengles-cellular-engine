package com.calmperson.cellularengine.domain.scene.dynamicaabbtree;

import com.calmperson.cellularengine.domain.shape.Rectangle;
import com.calmperson.cellularengine.domain.triplebuffer.Mutable;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayFIFOQueue;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;


public class DynamicAABBTree extends AABBTree implements Mutable {

    private final SpaceAllocator spaceAllocator = new SpaceAllocator();
    private final Int2ObjectMap<AABBTreeNode> lookup = new Int2ObjectOpenHashMap<>();
    private int nextId = 0;

    public void allocateSpace(Rectangle object) {
        spaceAllocator.allocate(object);
    }

    public void insert(Rectangle object) {
        AABBTreeNode node = new AABBTreeNode();
        node.id = nextId++;
        node.box = new AABBBox(
                object.getLeft(), object.getTop(),
                object.getRight(), object.getBottom()
        );
        node.object = object;

        lookup.put(object.getId(), node);

        insertLeaf(node);
    }

    public boolean remove(Rectangle object) {
        AABBTreeNode node = lookup.remove(object.getId());
        if (node == null) return false;

        removeNode(node);
        lookup.remove(object.getId());
        return true;
    }

    /**
     * Moves an object while optionally checking for collisions.
     * <p>
     * The function first removes the rectangle's current node from the tree to allow efficient collision checking.
     * If collision checking is enabled and a collision is detected, the original node is restored (rollback).
     * Otherwise, the rectangle is inserted into the tree at its new position.
     *
     * @param object The object to move.
     * @param shouldCheckCollision If true, the function checks for collisions before finalizing the move.
     * @return true if the rectangle was successfully moved without collisions (or collision checking is disabled), false otherwise.
     */
    public boolean move(Rectangle object, boolean shouldCheckCollision) {
        AABBTreeNode node = lookup.remove(object.getId());
        if (node == null) return false;

        removeNode(node);
        // Check for collisions if required
        if (shouldCheckCollision && hasCollision(object)) {
            // Rollback: restore the node if a collision occurs
            lookup.put(node.object.getId(), node);
            insertLeaf(node);
            return false;
        }

        // Insert rectangle at the new position
        insert(object);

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
            double costLeft = AABBBox.perimeterOf(best.left.box, node.box);
            double costRight = AABBBox.perimeterOf(best.right.box, node.box);
            best = (costLeft < costRight) ? best.left : best.right;
        }

        // create a new parent
        AABBTreeNode oldParent = best.parent;
        AABBTreeNode newParent = new AABBTreeNode();
        newParent.parent = oldParent;
        newParent.box = new AABBBox(best.box, node.box);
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

    private class SpaceAllocator {

        private final ObjectArrayFIFOQueue<Rectangle> deque = new ObjectArrayFIFOQueue<>();

        private void allocate(Rectangle start) {
            deque.clear();

            deque.enqueue(start);
            while (!deque.isEmpty()) {
                int size = deque.size();
                for (int s = 0; s < size; s++) {
                    Rectangle current = deque.dequeue();

                    ObjectArrayList<Rectangle> overlaps = get(current);
                    for (Rectangle other : overlaps) {
                        if (current.getId() == other.getId()) continue;

                        int shiftLeft  = other.getLeft()   - current.getRight();
                        int shiftRight = other.getRight()  - current.getLeft();
                        int shiftDown  = other.getBottom() - current.getTop();
                        int shiftUp    = other.getTop()    - current.getBottom();

                        int shiftX = ((Math.abs(shiftLeft) < Math.abs(shiftRight)) ? shiftLeft : shiftRight);
                        int shiftY = ((Math.abs(shiftDown) < Math.abs(shiftUp)) ? shiftDown : shiftUp);

                        int centerDeltaX = current.getCenterX() - start.getCenterX();
                        int centerDeltaY = current.getCenterY() - start.getCenterY();

                        if (Math.abs(shiftX) < Math.abs(shiftY)) {
                            shiftX = (centerDeltaX > 0) ? Math.abs(shiftX) : -Math.abs(shiftX);
                            other.update(
                                    other.getLeft() + shiftX, other.getTop(),
                                    other.getRight() + shiftX, other.getBottom()
                            );
                        } else {
                            shiftY = (centerDeltaY > 0) ? Math.abs(shiftY) : -Math.abs(shiftY);
                            other.update(
                                    other.getLeft(), other.getTop() + shiftY,
                                    other.getRight(), other.getBottom() + shiftY
                            );
                        }

                        remove(other);
                        insert(other);
                        deque.enqueue(other);

                    }

                }
            }


        }

    }

}
