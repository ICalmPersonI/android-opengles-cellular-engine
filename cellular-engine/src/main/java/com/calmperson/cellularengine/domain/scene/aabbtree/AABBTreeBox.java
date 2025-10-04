package com.calmperson.cellularengine.domain.scene.aabbtree;

import com.calmperson.cellularengine.domain.shape.Rectangle;

import org.jetbrains.annotations.NotNull;

public class AABBTreeBox extends Rectangle {

    AABBTreeBox(int left, int top, int right, int bottom) {
        super(left, top, right, bottom);
    }

    AABBTreeBox(AABBTreeBox a, AABBTreeBox b) {
        super(
                Math.min(a.getLeft(), b.getLeft()),
                Math.max(a.getTop(), b.getTop()),
                Math.max(a.getRight(), b.getRight()),
                Math.min(a.getBottom(), b.getBottom())
        );
    }

    void merge(AABBTreeBox a, AABBTreeBox b) {
        int left = Math.min(a.getLeft(), b.getLeft());
        int top = Math.max(a.getTop(), b.getTop());
        int right = Math.max(a.getRight(), b.getRight());
        int bottom = Math.min(a.getBottom(), b.getBottom());
        update(left, top, right, bottom);
    }

    static double perimeterOf(AABBTreeBox a, AABBTreeBox b) {
        int left = Math.min(a.getLeft(), b.getLeft());
        int top = Math.max(a.getTop(), b.getTop());
        int right = Math.max(a.getRight(), b.getRight());
        int bottom = Math.min(a.getBottom(), b.getBottom());

        int width = right - left + 1;
        int height = top - bottom + 1;
        return 2 * (width + height);
    }

    @Override
    public @NotNull AABBTreeBox copy() {
        return new AABBTreeBox(getLeft(), getTop(), getRight(), getBottom());
    }
}
