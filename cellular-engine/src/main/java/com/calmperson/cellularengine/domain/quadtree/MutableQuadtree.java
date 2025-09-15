package com.calmperson.cellularengine.domain.quadtree;



import static java.lang.Math.max;

import com.calmperson.cellularengine.domain.triplebuffer.Mutable;

import java.util.List;

import it.unimi.dsi.fastutil.shorts.Short2ObjectMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectOpenHashMap;

public class MutableQuadtree<T extends Rectangle> extends Quadtree<T> implements Mutable {

    private final int maxDepth;
    private final Short2ObjectMap<QuadtreeNode> lookup = new Short2ObjectOpenHashMap<>();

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

    public void add(T rectangle) {
        if (!rectangle.fitsInside(root) || rectangle.getWidth() > root.getWidth() || rectangle.getHeight() > root.getHeight()) {
            expand(rectangle.getLeft(), rectangle.getTop(), rectangle.getRight(), rectangle.getBottom());
        }
        insert(root, rectangle, 0);
    }

    public T remove(short id) {
        if (!lookup.containsKey(id)) return null;

        QuadtreeNode node = lookup.remove(id);
        List<Rectangle> leaves = node.getLeaves();
        Rectangle target = leaves.stream().filter(rectangle -> rectangle.getId() == id).findFirst().orElse(null);
        if (target != null) {
            leaves.remove(target);
            return (T) target;
        }

        return null;
    }

    public void clear() {
        clear(root);
    }

    private void clear(QuadtreeNode node) {
        if (node == null) return;
        node.getLeaves().clear();
        for (int i = 0; i < 4; i++) {
            clear(node.nodes[i]);
        }
    }

    private void insert(QuadtreeNode node, Rectangle rectangle, int depth) {
        if (node.nodes[0] == null) {
            if (depth >= maxDepth) {
                node.split();
                addToNode(node, rectangle);
                return;
            }
            node.split();
        }

        if (rectangle.fitsInside(node.nodes[0])) insert(node.nodes[0], rectangle, depth + 1);
        else if (rectangle.fitsInside(node.nodes[1])) insert(node.nodes[1], rectangle, depth + 1);
        else if (rectangle.fitsInside(node.nodes[2])) insert(node.nodes[2], rectangle, depth + 1);
        else if (rectangle.fitsInside(node.nodes[3])) insert(node.nodes[3], rectangle, depth + 1);
        else addToNode(node, rectangle);
    }

    private void addToNode(QuadtreeNode node, Rectangle rectangle) {
        short id = rectangle.getId();
        node.add(rectangle);
        lookup.put(id, node);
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

        root = new QuadtreeNode(left, top, right, bottom);
        root.split();

        int index;
        if (oldRoot.fitsInside(root.nodes[0])) index = 0;
        else if (oldRoot.fitsInside(root.nodes[1])) index = 1;
        else if (oldRoot.fitsInside(root.nodes[2])) index = 2;
        else if (oldRoot.fitsInside(root.nodes[3])) index = 3;
        else throw new IllegalStateException();

        root.nodes[index].split();
        System.arraycopy(oldRoot.nodes, 0, root.nodes[index].nodes, 0, 4);
    }

}
