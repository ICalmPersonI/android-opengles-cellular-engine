package com.calmperson.cellularengine.domain.scene.dynamicaabbtree;

import com.calmperson.cellularengine.domain.shape.Rectangle;
import com.calmperson.cellularengine.domain.triplebuffer.Mutable;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayFIFOQueue;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;


public class DynamicAABBTree extends AABBTree implements Mutable {

    private static final int MARGIN = 1;

    private final SpaceAllocator spaceAllocator = new SpaceAllocator();
    private final Int2ObjectMap<AABBTreeNode> lookup = new Int2ObjectOpenHashMap<>();
    private int nextId = 0;

    public void allocateSpace(Rectangle rectangle) {
        spaceAllocator.allocate(rectangle);
    }

    public boolean insert(Rectangle rectangle, boolean shouldCheckCollision) {
        AABBTreeNode node = new AABBTreeNode();
        node.id = nextId++;
        node.box = new AABBBox(
                rectangle.getLeft(), rectangle.getTop(),
                rectangle.getRight(), rectangle.getBottom(),
                MARGIN
        );
        node.object = rectangle;

        lookup.put(rectangle.getId(), node);

        return insertLeaf(node, shouldCheckCollision);
    }

    public boolean remove(Rectangle rectangle) {
        AABBTreeNode node = lookup.get(rectangle.getId());
        if (node == null) return false;

        remove(node);
        lookup.remove(rectangle.getId());
        return true;
    }

    public boolean move(Rectangle rectangle, boolean shouldCheckCollision) {
        AABBTreeNode node = lookup.get(rectangle.getId());
        if (node == null) return false;

        if (node.box.enclosesWithMargin(rectangle)) {
            return true;
        }

        remove(node);

        boolean inserted = insert(rectangle, shouldCheckCollision);
        if (!inserted) {
            // rollback
            lookup.put(node.object.getId(), node);
            insertLeaf(node, false);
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

    private boolean insertLeaf(AABBTreeNode node, boolean shouldCheckCollision) {
        if (root == null) {
            root = node;
            return true;
        }

        if (shouldCheckCollision && hasCollision(root, node.box)) {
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
                        insert(other, false);
                        deque.enqueue(other);

                    }

                }
            }


        }

    }

}
