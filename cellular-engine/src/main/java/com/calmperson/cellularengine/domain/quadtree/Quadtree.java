package com.calmperson.cellularengine.domain.quadtree;


import static com.calmperson.cellularengine.adapter.CoordinateAdapter.pack;

import java.util.Arrays;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;

public class Quadtree {

    private final QuadtreeNode root;

    private final ObjectArrayList<QuadtreeNode> nodes = new ObjectArrayList<>();

    public Quadtree(int left, int top, int right, int bottom) {
        this.root = new QuadtreeNode(left, top, right, bottom);
        build(root);
    }

    public void markAllClean() {
        for (int i = 0; i < nodes.size(); i++) {
            nodes.get(i).isDirty = false;
        }
    }

    public void markDirty(int x, int y) {
        markDirty(root, x, y);
    }

    private void markDirty(QuadtreeNode node, int x, int y) {
        if (node.isDirty) return;
        if (node.children[0] == null) return;
        node.isDirty = true;

        for (int i = 0; i < 4; i++) {
            if (node.children[i].contains(x, y)) {
                markDirty(node.children[i], x, y);
            }
        }
    }

    private void build(QuadtreeNode node) {
        if (node.getWidth() == 0 || node.getHeight() == 0) return;
        if (node.children[0] == null) {
            node.split();
            nodes.addAll(Arrays.asList(node.children).subList(0, 4));
        }

        build(node.children[0]); build(node.children[1]);
        build(node.children[2]); build(node.children[3]);
    }

    public long getRange() {
        return getRange(root);
    }

    private long getRange(QuadtreeNode node) {
        if (node.isDirty) return pack(node.getLeft(), node.getBottom());
        if (node.children[0] == null) return 0;

        for (int i = 0; i < 4; i++) {
            long range = getRange(node.children[0]);
            if (range != 0) return range;
        }

        return 0;
    }

    public void printTree() {
        printTree(root, 0);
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
