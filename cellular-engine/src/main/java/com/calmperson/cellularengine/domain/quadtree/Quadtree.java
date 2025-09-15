package com.calmperson.cellularengine.domain.quadtree;

import com.calmperson.cellularengine.domain.triplebuffer.Immutable;
import com.calmperson.cellularengine.domain.triplebuffer.Mutable;

import org.jetbrains.annotations.NotNull;

import java.util.List;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;

public class Quadtree<T extends Rectangle> implements Immutable {

    protected QuadtreeNode root = new QuadtreeNode(0, 0, 0, 0);

    @SuppressWarnings("unchecked")
    @Override
    public void copyFrom(@NotNull Mutable mutable) {
        this.root = ((MutableQuadtree<T>) mutable).root.copy();
    }

    public void printTree() {
        printTree(root, 0);
    }

    private final ObjectArrayList<ObjectArrayList<T>> result = new ObjectArrayList<>();
    public ObjectArrayList<ObjectArrayList<T>> get(int x, int y) {
        for (short i = 0; i < result.size(); i++) {
            List<T> list = result.get(i);
            if (list == null) continue;
            list.clear();
        }
        retrieveByPoint(root, x, y);
        return result;
    }

    public ObjectArrayList<ObjectArrayList<T>> get(int xMin, int yMin, int xMax, int yMax) {
        for (short i = 0; i < result.size(); i++) {
            List<T> list = result.get(i);
            if (list == null) continue;
            list.clear();
        }
        retrieveByArea(root, xMin, yMax, xMax, yMin);
        return result;
    }

    private void retrieveByArea(QuadtreeNode node, int left, int top, int right, int bottom) {
        for (Rectangle rectangle : node.getLeaves()) {
            short layer = rectangle.getLayer();
            if (result.size() <= layer || result.get(layer) == null) {
                result.size(layer);
                result.add(layer, new ObjectArrayList<>());
            }
            result.get(layer).add((T) rectangle);
        }

        if (node.nodes[0] == null) return;

        for (int i = 0; i < 4; i++) {
            if (node.nodes[i].intersects(left, top, right, bottom)) {
                retrieveByArea(node.nodes[i], left, top, right, bottom);
            }
        }
    }

    private void retrieveByPoint(QuadtreeNode node, int x, int y) {
        for (Rectangle rectangle : node.getLeaves()) {
            short layer = rectangle.getLayer();
            if (result.size() <= layer || result.get(layer) == null) {
                result.size(layer);
                result.add(layer, new ObjectArrayList<>());
            }
            if (!rectangle.contains(x, y)) continue;
            result.get(layer).add((T) rectangle);

        }

        if (node.nodes[0] == null) return;

        for (int i = 0; i < 4; i++) {
            if (node.nodes[i].contains(x, y)) {
                retrieveByPoint(node.nodes[i], x, y);
            }
        }

    }

    private void printTree(QuadtreeNode node, int level) {
        if (node == null) return;

        String indent = new String(new char[level]).replace("\0", "  ");
        System.out.println(indent + "Level " + level + ", " + node);

        for (QuadtreeNode child : node.nodes) {
            printTree(child, level + 1);
        }
    }

}
