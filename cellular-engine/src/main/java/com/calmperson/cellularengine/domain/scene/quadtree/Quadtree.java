package com.calmperson.cellularengine.domain.scene.quadtree;

import com.calmperson.cellularengine.domain.triplebuffer.Immutable;
import com.calmperson.cellularengine.domain.triplebuffer.Mutable;

import org.jetbrains.annotations.NotNull;

import java.util.List;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;

public class Quadtree implements Immutable {

    protected QuadtreeNode root = new QuadtreeNode(0, 0, 0, 0);

    private final ObjectArrayList<Rectangle> result = new ObjectArrayList<>();

    @Override
    public void copyFrom(@NotNull Mutable mutable) {
        MutableQuadtree from = (MutableQuadtree) mutable;
        this.root = from.root.copy();
    }

    public void printTree() {
        printTree(root, 0);
    }

    public ObjectArrayList<Rectangle> get(int x, int y) {
        result.clear();

        retrieveByPoint(root, x, y);
        return result;
    }

    public ObjectArrayList<Rectangle> get(int xMin, int yMin, int xMax, int yMax) {
        result.clear();

        retrieveByArea(root, xMin, yMax, xMax, yMin);
        return result;
    }

    public ObjectArrayList<Rectangle> getAll() {
        result.clear();

        getAll(root);
        return result;
    }

    public boolean hasCollision(
            Rectangle rectangle,
            int leftMargin, int topMargin, int rightMargin, int bottomMargin
    ) {
        return hasCollision(
                rectangle.getLeft(), rectangle.getTop(), rectangle.getRight(), rectangle.getBottom(),
                leftMargin, topMargin, rightMargin, bottomMargin
        );
    }

    public boolean hasCollision(
            int left, int top, int right, int bottom, int leftMargin,
            int topMargin, int rightMargin, int bottomMargin
    ) {
        return checkCollision(root, left - leftMargin, top + topMargin, right + rightMargin, bottom - bottomMargin);
    }

    public <T> boolean contains(int x, int y, Class<T> tClass) {
        return contains(root, x, y, tClass);
    }

    private void retrieveByArea(QuadtreeNode node, int left, int top, int right, int bottom) {
        List<Rectangle> leaves = node.getLeaves();
        for (int i = 0; i < leaves.size(); i++) {
            Rectangle leaf = leaves.get(i);
            if (leaf.intersects(left, top, right, bottom)) {
                result.add(leaf);
            }
        }

        if (node.children[0] == null) return;

        for (int i = 0; i < 4; i++) {
            if (node.children[i].intersects(left, top, right, bottom)) {
                retrieveByArea(node.children[i], left, top, right, bottom);
            }
        }
    }

    private void retrieveByPoint(QuadtreeNode node, int x, int y) {
        List<Rectangle> leaves = node.getLeaves();
        for (int i = 0; i < leaves.size(); i++) {
            Rectangle leaf = leaves.get(i);
            if (leaf.contains(x, y)) {
                result.add(leaf);
            }
        }

        if (node.children[0] == null) return;

        for (int i = 0; i < 4; i++) {
            if (node.children[i].contains(x, y)) {
                retrieveByPoint(node.children[i], x, y);
            }
        }

    }

    private void getAll(QuadtreeNode node) {
        result.addAll(node.getLeaves());

        if (node.children[0] == null) return;

        for (int i = 0; i < 4; i++) {
            getAll(node.children[i]);
        }
    }

    private boolean checkCollision(QuadtreeNode node, int left, int top, int right, int bottom) {
        List<Rectangle> leaves = node.getLeaves();
        for (int i = 0; i < leaves.size(); i++) {
            Rectangle leaf = leaves.get(i);
            if (leaf.intersects(left, top, right, bottom)) return true;
        }

        if (node.children[0] == null) return false;

        for (int i = 0; i < 4; i++) {
            if (node.children[i].intersects(left, top, right, bottom)) {
                if (checkCollision(node.children[i], left, top, right, bottom)) return true;
            }
        }

        return false;
    }

    private <T> boolean contains(QuadtreeNode node, int x, int y, Class<T> tClass) {
        List<Rectangle> leaves = node.getLeaves();
        for (int i = 0; i < leaves.size(); i++) {
            Rectangle leaf = leaves.get(i);
            if (leaf.contains(x, y) && tClass.isInstance(leaf)) return true;
        }

        if (node.children[0] == null) return false;

        for (int i = 0; i < 4; i++) {
            if (node.children[i].contains(x, y)) {
                if (contains(node.children[i], x, y, tClass)) return true;
            }
        }

        return false;
    }

    private void printTree(QuadtreeNode node, int level) {
        if (node == null) return;

        String indent = new String(new char[level]).replace("\0", "  ");
        System.out.println(indent + "Level " + level + ", " + node);

        for (QuadtreeNode child : node.children) {
            printTree(child, level + 1);
        }
    }

}
