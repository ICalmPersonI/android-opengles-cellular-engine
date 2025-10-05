package com.calmperson.cellularengine.domain.scene.aabbtree;

import com.calmperson.cellularengine.domain.shape.Rectangle;
import com.calmperson.cellularengine.domain.triplebuffer.Immutable;
import com.calmperson.cellularengine.domain.triplebuffer.Mutable;

import org.jetbrains.annotations.NotNull;

import it.unimi.dsi.fastutil.objects.ObjectArrayFIFOQueue;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.shorts.Short2ObjectMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectOpenHashMap;

public abstract class AABBTree implements Immutable {

    // key: Rectangle's id    value: TreeNode
    protected final Short2ObjectMap<AABBTreeNode> lookup = new Short2ObjectOpenHashMap<>();

    protected AABBTreeNode root;

    @Override
    public void copyFrom(@NotNull Mutable mutable) {
        DynamicAABBTree from = (DynamicAABBTree) mutable;
        root = from.root.copy(null);
    }

    private final ObjectArrayList<Rectangle> result = new ObjectArrayList<>();
    private final ObjectArrayFIFOQueue<AABBTreeNode> stack = new ObjectArrayFIFOQueue<>();

    public <T extends Rectangle> T get(short id, Class<T> tClass) {
        AABBTreeNode node = lookup.get(id);
        if (node == null) return null;
        Rectangle object = lookup.get(id).object;
        if (!tClass.isInstance(object)) return null;
        return tClass.cast(object);
    }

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

    public <T extends Rectangle> T get(int x, int y, Class<T> tClass) {
        result.clear();
        if (root == null) return null;

        stack.clear();
        stack.enqueueFirst(root);
        while (!stack.isEmpty()) {
            AABBTreeNode node = stack.dequeue();
            if (!node.box.contains(x, y)) continue;
            if (node.isLeaf() && node.object.contains(x, y) && tClass.isInstance(node.object)) {
                return tClass.cast(node.object);
            }
            stack.enqueueFirst(node.left);
            stack.enqueueFirst(node.right);
        }
        return null;
    }

    public boolean hasCollision(Rectangle rectangle) {
        return hasCollision(rectangle.getLeft(), rectangle.getTop(), rectangle.getRight(), rectangle.getBottom());
    }

    public boolean hasCollision(int left, int top, int right, int bottom) {
        if (root == null) return false;

        stack.clear();
        stack.enqueueFirst(root);
        while (!stack.isEmpty()) {
            AABBTreeNode node = stack.dequeue();
            if (!node.box.intersects(left, top, right, bottom)) continue;
            if (node.isLeaf() && node.object.intersects(left, top, right, bottom)) return true;
            stack.enqueueFirst(node.left);
            stack.enqueueFirst(node.right);
        }

        return false;
    }

    public void printTree() {
        printTree(root, 0);
    }

    private void printTree(AABBTreeNode node, int level) {
        if (node == null) return;

        String indent = new String(new char[level]).replace("\0", "  ");
        System.out.println(indent + "Level " + level + ", " + node);

        printTree(node.left, level + 1);
        printTree(node.right, level + 1);
    }

}
