package com.calmperson.cellularengine.adapter;

import com.badlogic.gdx.utils.NumberUtils;
import com.calmperson.cellularengine.data.celldataholder.CellData;

public abstract class CellDataAdapter {

    protected long pack(CellData value) {
        long abgr = ((long) value.getColor().toIntBits()) & 0xFFFFFFFFL;
        long rgba = ((abgr & 0x000000FF) << 24) | // R
                ((abgr & 0x0000FF00) << 8)  | // G
                ((abgr & 0x00FF0000) >> 8);   // B

        return (rgba << 32) |
                (( (long) value.getGeneration() & 0xFFFF) << 16) |
                (( (long) value.getType() & 0xFF) << 8) |
                (( (long) value.getOpacity() & 0x0F) << 4) |
                ( (long) value.getHeat() & 0x0F);
    }

    protected float getColorFloatBits(long value) {
        int rgb = (int) (value >> 32);
        return toFloatColorFromRGB(
                ((rgb >> 24) & 0xFF) / 255f,
                ((rgb >> 16) & 0xFF) / 255f,
                ((rgb >> 8)  & 0xFF) / 255f
        );
    }

    private float toFloatColorFromRGB(float r, float g, float b) {
        int rInt = (int)(r * 255.0f);
        int gInt = (int)(g * 255.0f);
        int bInt = (int)(b * 255.0f);
        int rgba = (255 << 24) | (rInt << 16) | (gInt << 8) | bInt;
        return NumberUtils.intToFloatColor(rgba);
    }

    /*
    protected Color getColor(long value) {
        int rgb = (int) (value >> 32);
        Color color = new Color();
        color.r = ((rgb >> 24) & 0xFF) / 255f;
        color.g = ((rgb >> 16) & 0xFF) / 255f;
        color.b = ((rgb >> 8)  & 0xFF) / 255f;
        color.a = 1.0f;
        return color;
    }

     */

    protected int getGeneration(long value) {
        return (int) (value >> 16) & 0xFFFF;
    }

    protected int getType(long value) {
        return (int) (value >> 8) & 0xFF;
    }

    protected int getOpacity(long value) {
        return (int) (value >> 4) & 0x0F;
    }

    protected int getHeat(long value) {
        return (int) value & 0x0F;
    }

    /*
    protected CellData unpack(long value) {
        return new CellData(
                getColor(value), getGeneration(value), getType(value),
                getOpacity(value), getHeat(value)
        );
    }

     */
}
