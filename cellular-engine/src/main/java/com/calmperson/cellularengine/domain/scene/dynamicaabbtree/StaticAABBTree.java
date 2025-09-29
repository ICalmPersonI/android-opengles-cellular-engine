package com.calmperson.cellularengine.domain.scene.dynamicaabbtree;

import com.calmperson.cellularengine.domain.quadtree.Rectangle;
import com.calmperson.cellularengine.domain.triplebuffer.Immutable;
import com.calmperson.cellularengine.domain.triplebuffer.Mutable;

import org.jetbrains.annotations.NotNull;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;

public class StaticAABBTree implements Immutable {
    @Override
    public void copyFrom(@NotNull Mutable mutable) {

    }

    private final ObjectArrayList<Rectangle> result = new ObjectArrayList<>();

    public ObjectArrayList<Rectangle> get(int x, int y) {
        return result;
    }

    public ObjectArrayList<Rectangle> get(int minX, int minY, int maxX, int maxY) {
        return result;
    }

    public <T extends Rectangle> boolean contains(int x, int y, Class<T> tClass) {
        return false;
    }

}
