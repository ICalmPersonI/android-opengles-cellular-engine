package com.calmperson.cellularengine.domain.scene.dynamicaabbtree;

import com.calmperson.cellularengine.domain.shape.Rectangle;

public class AABBTreeNode {

    int id;
    AABBBox box;
    AABBTreeNode parent;
    AABBTreeNode left, right;
    Rectangle object;

    boolean isLeaf() {
        return left == null && right == null;
    }

    public AABBTreeNode copy(AABBTreeNode parent) {
        AABBTreeNode node = new AABBTreeNode();
        node.id = this.id;
        node.box = this.box.copy();
        node.parent = parent;
        if (this.left != null) {
            node.left = this.left.copy(parent);
        }
        if (this.right != null) {
            node.right = this.right.copy(parent);
        }
        if (this.object != null) {
            node.object = this.object.copy();
        }
        return node;
    }

    @Override
    public String toString() {
        return "id=" + id + " box=" + box.toString() + " isLeaf=" + isLeaf();
    }

}
