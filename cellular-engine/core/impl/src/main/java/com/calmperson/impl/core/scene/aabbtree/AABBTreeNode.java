package com.calmperson.impl.core.scene.aabbtree;

import com.calmperson.api.core.scene.Rectangle;

import java.util.UUID;

public class AABBTreeNode<T extends Rectangle> {

    UUID id;
    AABBTreeBox box;
    AABBTreeNode<T> parent;
    AABBTreeNode<T> left, right;
    T object;

    boolean isLeaf() {
        return left == null && right == null;
    }

    public AABBTreeNode<T> copy(AABBTreeNode<T> parent) {
        AABBTreeNode<T> node = new AABBTreeNode<>();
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
            node.object = (T) this.object.copy();
        }
        return node;
    }

    @Override
    public String toString() {
        return "id=" + id + " box=" + box.toString() + " isLeaf=" + isLeaf();
    }

}
