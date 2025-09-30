package com.calmperson.cellularengine.domain.scene.dynamicaabbtree;

import com.calmperson.cellularengine.domain.shape.Rectangle;

import org.jetbrains.annotations.NotNull;

public class AABBBox extends Rectangle {

    private final int margin;

    AABBBox(int left, int top, int right, int bottom, int margin) {
        super(left, top, right, bottom);
        this.margin = margin;
    }

    void expand(AABBBox other) {
        int left = Math.min(getLeft(), other.getLeft());
        int top = Math.max(getTop(), other.getTop());
        int right = Math.max(getRight(), other.getRight());
        int bottom = Math.min(getBottom(), other.getBottom());
        update(left, top, right, bottom);
    }

    boolean enclosesWithMargin(Rectangle rectangle) {
        return encloses(
                rectangle.getLeft() - margin, rectangle.getTop() + margin,
                rectangle.getRight() + margin, rectangle.getBottom() - margin
        );
    }

    double perimeter() {
        return 2 * (getWidth() + getHeight());
    }

    static AABBBox merge(AABBBox a, AABBBox b) {
        return new AABBBox(
                Math.min(a.getLeft(), b.getLeft()),
                Math.max(a.getTop(), b.getTop()),
                Math.max(a.getRight(), b.getRight()),
                Math.min(a.getBottom(), b.getBottom()),
                Math.max(a.margin, b.margin)
        );
    }

    @Override
    public @NotNull AABBBox copy() {
        return new AABBBox(getLeft(), getTop(), getRight(), getBottom(), margin);
    }
}
