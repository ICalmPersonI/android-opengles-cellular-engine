package com.calmperson.cellularengine.adapter;

import com.badlogic.gdx.graphics.Color;
import com.calmperson.cellularengine.data.celldataholder.CellData;

public abstract class UniversalAdapter {

    private final CoordinateAdapter coordinateAdapter = new CoordinateAdapter() { };
    private final CellDataAdapter cellDataAdapter = new CellDataAdapter() { };

    protected long pack(int x, int y) {
        return coordinateAdapter.pack(x, y);
    }

    protected int getX(long value) {
        return coordinateAdapter.getX(value);
    }

    protected int getY(long value) {
        return coordinateAdapter.getY(value);
    }

    protected long pack(CellData value) {
        return cellDataAdapter.pack(value);
    }

    /*
    protected Color getColor(long value) {
        return cellDataAdapter.getColor(value);
    }

     */

    protected int getGeneration(long value) {
        return cellDataAdapter.getGeneration(value);
    }

    protected int getType(long value) {
        return cellDataAdapter.getType(value);
    }

    protected int getOpacity(long value) {
        return cellDataAdapter.getOpacity(value);
    }

    protected int getHeat(long value) {
        return cellDataAdapter.getHeat(value);
    }

    /*
    protected CellData unpack(long value) {
        return cellDataAdapter.unpack(value);
    }

     */

}
