package com.calmperson.cellularengine.domain.quadtree;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class QuadtreeNode extends Rectangle {

    private final ArrayList<Rectangle> leaves;
    final QuadtreeNode[] nodes;

    QuadtreeNode(int left, int top, int right, int bottom) {
        super(
                left + (right - left) / 2, bottom + (top - bottom) / 2,
                left, top, right, bottom
        );
        this.leaves = new ArrayList<>();
        this.nodes = new QuadtreeNode[4];
    }

    void add(Rectangle rectangle) {
        if (leaves.contains(rectangle)) return;
        leaves.add(rectangle);
    }

    void split() {
        int left = getLeft(); int top = getTop(); int right = getRight(); int bottom = getBottom();
        nodes[0] = new QuadtreeNode(left, top, (left + right) / 2, (top + bottom) / 2);  // NW
        nodes[1] = new QuadtreeNode(left, (top + bottom) / 2, (left + right) / 2, bottom);  // NE
        nodes[2] = new QuadtreeNode((left + right) / 2, top, right, (top + bottom) / 2);    // SW
        nodes[3] = new QuadtreeNode((left + right) / 2, (top + bottom) / 2, right, bottom);    // SE
    }

    List<Rectangle> getLeaves() {
        return leaves;
    }

    @NotNull
    @Override
    public QuadtreeNode copy() {
        QuadtreeNode node = new QuadtreeNode(getLeft(), getTop(), getRight(), getBottom());
        for (Rectangle leaf : this.leaves) {
            node.leaves.add(leaf.copy());
        }
        for (int i = 0; i < 4; i++) {
            if (this.nodes[i] == null) continue;
            node.nodes[i] = this.nodes[i].copy();
        }
        return node;
    }

    @NotNull
    @Override
    public String toString() {
        StringBuilder strLeaves = new StringBuilder();
        for (Rectangle leaf : leaves) {
            strLeaves.append(leaf).append(" ");
        }
        return "Node(l=" + getLeft() + " t=" + getTop() + " r=" + getRight() + " b=" + getBottom() + "), width=" + getWidth() + " height=" + getHeight() + " leaves=" + strLeaves;
    }
}
