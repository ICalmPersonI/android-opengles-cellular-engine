package com.calmperson.impl.core.scene.aabbtree;

import com.calmperson.api.core.scene.Rectangle;


import java.util.UUID;

import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayFIFOQueue;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;

public abstract class AABBTree<T extends Rectangle> {

    // key: Rectangle's id    value: TreeNode
    protected final Object2ObjectMap<UUID, AABBTreeNode<T>> lookup = new Object2ObjectOpenHashMap<>();

    protected AABBTreeNode<T> root;

    private final ObjectArrayList<T> result = new ObjectArrayList<>();
    private final ObjectArrayFIFOQueue<AABBTreeNode<T>> stack = new ObjectArrayFIFOQueue<>();

    public T get(UUID id) {
        AABBTreeNode<T> node = lookup.get(id);
        if (node == null) return null;
        return lookup.get(id).object;
    }

    public T get(int x, int y) {
        result.clear();
        if (root == null) return null;

        stack.clear();
        stack.enqueueFirst(root);
        while (!stack.isEmpty()) {
            AABBTreeNode<T> node = stack.dequeue();
            if (!node.box.contains(x, y)) continue;
            if (node.isLeaf() && node.object.contains(x, y)) {
                return node.object;
            }
            stack.enqueueFirst(node.left);
            stack.enqueueFirst(node.right);
        }
        return null;
    }

    public ObjectArrayList<T> get(int minX, int minY, int maxX, int maxY) {
        result.clear();
        if (root == null) return result;

        stack.clear();
        stack.enqueueFirst(root);
        while (!stack.isEmpty()) {
            AABBTreeNode<T> node = stack.dequeue();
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

    public boolean hasCollision(Rectangle rectangle) {
        return hasCollision(rectangle.getLeft(), rectangle.getTop(), rectangle.getRight(), rectangle.getBottom());
    }

    public boolean hasCollision(int left, int top, int right, int bottom) {
        if (root == null) return false;

        stack.clear();
        stack.enqueueFirst(root);
        while (!stack.isEmpty()) {
            AABBTreeNode<T> node = stack.dequeue();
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

    private void printTree(AABBTreeNode<T> node, int level) {
        if (node == null) return;

        String indent = new String(new char[level]).replace("\0", "  ");
        System.out.println(indent + "Level " + level + ", " + node);

        printTree(node.left, level + 1);
        printTree(node.right, level + 1);
    }

}
