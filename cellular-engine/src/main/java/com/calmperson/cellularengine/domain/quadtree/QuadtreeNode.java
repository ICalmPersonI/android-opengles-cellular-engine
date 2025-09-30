package com.calmperson.cellularengine.domain.quadtree;


import com.calmperson.cellularengine.domain.shape.Rectangle;

import org.jetbrains.annotations.NotNull;


public class QuadtreeNode extends Rectangle {

    boolean isDirty = true;
    final QuadtreeNode[] children;

    QuadtreeNode(int left, int top, int right, int bottom) {
        super(left, top, right, bottom);
        this.children = new QuadtreeNode[4];
    }

    void split() {
        int left = getLeft();
        int top = getTop();
        int right = getRight();
        int bottom = getBottom();
        int midX = (left + right) / 2;
        int midY = (top + bottom) / 2;

        children[0] = new QuadtreeNode(left, top, midX, midY);      // NW
        children[1] = new QuadtreeNode(midX, top, right, midY);     // NE
        children[2] = new QuadtreeNode(left, midY, midX, bottom);   // SW
        children[3] = new QuadtreeNode(midX, midY, right, bottom);  // SE
    }

    @NotNull
    @Override
    public QuadtreeNode copy() {
        QuadtreeNode node = new QuadtreeNode(getLeft(), getTop(), getRight(), getBottom());
        for (int i = 0; i < 4; i++) {
            if (this.children[i] == null) continue;
            node.children[i] = this.children[i].copy();
        }
        return node;
    }

    @NotNull
    @Override
    public String toString() {
        return "Node(l=" + getLeft() + " t=" + getTop() + " r=" + getRight() + " b=" + getBottom() + ")," +
                " width=" + getWidth() + " height=" + getHeight();
    }

}
