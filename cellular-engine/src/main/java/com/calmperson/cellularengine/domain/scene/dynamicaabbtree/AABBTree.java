package com.calmperson.cellularengine.domain.scene.dynamicaabbtree;

import com.calmperson.cellularengine.domain.shape.Rectangle;
import com.calmperson.cellularengine.domain.triplebuffer.Immutable;
import com.calmperson.cellularengine.domain.triplebuffer.Mutable;

import org.jetbrains.annotations.NotNull;

import it.unimi.dsi.fastutil.objects.ObjectArrayFIFOQueue;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;

public class AABBTree implements Immutable {

    protected AABBTreeNode root;

    @Override
    public void copyFrom(@NotNull Mutable mutable) {
        DynamicAABBTree from = (DynamicAABBTree) mutable;
        root = from.root.copy(null);
    }

    private final ObjectArrayList<Rectangle> result = new ObjectArrayList<>();
    private final ObjectArrayFIFOQueue<AABBTreeNode> stack = new ObjectArrayFIFOQueue<>();

    public ObjectArrayList<Rectangle> get(int minX, int minY, int maxX, int maxY) {
        result.clear();
        if (root == null) return result;

        stack.clear();
        stack.enqueueFirst(root);
        while (!stack.isEmpty()) {
            AABBTreeNode node = stack.dequeue();
            if (!node.box.intersects(minX, maxY, maxX, minY)) continue;
            if (node.isLeaf()) {
                result.add(node.object);
            } else {
                stack.enqueueFirst(node.left);
                stack.enqueueFirst(node.right);
            }
        }
        return result;
    }

    public Rectangle get(int x, int y) {
        result.clear();
        if (root == null) return null;

        stack.clear();
        stack.enqueueFirst(root);
        while (!stack.isEmpty()) {
            AABBTreeNode node = stack.dequeue();
            if (!node.box.contains(x, y)) continue;
            if (node.isLeaf()) {
                if (node.object.contains(x, y)) return node.object;
            } else {
                stack.enqueueFirst(node.left);
                stack.enqueueFirst(node.right);
            }
        }
        return null;
    }

    public <T extends Rectangle> boolean contains(int x, int y, Class<T> tClass) {
        if (root == null) return false;

        stack.clear();
        stack.enqueueFirst(root);
        while (!stack.isEmpty()) {
            AABBTreeNode node = stack.dequeue();
            if (!node.box.contains(x, y)) continue;
            if (node.isLeaf()) {
                if (node.object.contains(x, y) && tClass.isInstance(node.object)) return true;
            } else {
                stack.enqueueFirst(node.left);
                stack.enqueueFirst(node.right);
            }
        }
        return false;
    }

    public boolean hasCollision(Rectangle rectangle) {
        return hasCollision(root, rectangle.getLeft(), rectangle.getTop(), rectangle.getRight(), rectangle.getBottom());
    }

    public boolean hasCollision(int left, int top, int right, int bottom) {
        return hasCollision(root, left, top, right, bottom);
    }

    public void printTree() {
        printTree(root, 0);
    }

    protected ObjectArrayList<Rectangle> get(Rectangle rectangle) {
        result.clear();
        if (root == null) return result;

        stack.clear();
        stack.enqueueFirst(root);
        while (!stack.isEmpty()) {
            AABBTreeNode node = stack.dequeue();
            if (!rectangle.strictlyIntersects(node.box)) continue;
            if (node.isLeaf()) {
                result.add(node.object);
            } else {
                stack.enqueueFirst(node.left);
                stack.enqueueFirst(node.right);
            }
        }
        return result;
    }

    protected boolean hasCollision(AABBTreeNode node, int left, int top, int right, int bottom) {
        if (node == null) return false;

        if (!node.box.intersects(left, top, right, bottom)) return false;

        if (node.isLeaf()) {
            return node.object.intersects(left, top, right, bottom);
        }

        return hasCollision(node.left, left, top, right, bottom) || hasCollision(node.right, left, top, right, bottom);
    }

    private void printTree(AABBTreeNode node, int level) {
        if (node == null) return;

        String indent = new String(new char[level]).replace("\0", "  ");
        System.out.println(indent + "Level " + level + ", " + node);

        printTree(node.left, level + 1);
        printTree(node.right, level + 1);
    }

}
