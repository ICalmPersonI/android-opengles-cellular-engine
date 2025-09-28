package com.calmperson.cellularengine.domain.scene.quadtree;

import org.jetbrains.annotations.NotNull;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;

public class QuadtreeNode extends Rectangle {

    private final ObjectArrayList<Rectangle> leaves;
    final QuadtreeNode[] children;

    QuadtreeNode(int left, int top, int right, int bottom) {
        super(left, top, right, bottom);
        this.leaves = new ObjectArrayList<>();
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

    void add(Rectangle rectangle) {
        leaves.add(rectangle);
    }

    boolean remove(Rectangle rectangle) {
        for (int i = 0; i < leaves.size(); i++) {
            if (leaves.get(i).equals(rectangle)) {
                leaves.remove(i);
                return true;
            }
        }
        return false;
    }

    public ObjectArrayList<Rectangle> getLeaves() {
        return leaves;
    }

    @NotNull
    @Override
    public QuadtreeNode copy() {
        QuadtreeNode node = new QuadtreeNode(getLeft(), getTop(), getRight(), getBottom());
        for (int i = 0; i < this.leaves.size(); i++) {
            Rectangle leaf = this.leaves.get(i);
            node.leaves.add(leaf.copy());
        }
        for (int i = 0; i < 4; i++) {
            if (this.children[i] == null) continue;
            node.children[i] = this.children[i].copy();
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
