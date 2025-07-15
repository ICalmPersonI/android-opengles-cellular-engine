package com.calmperson.cellularengine.data.celldataholder;

import com.badlogic.gdx.graphics.Color;

import java.util.Objects;

public class CellData {

    final Color color;
    final short generation;
    final byte type;
    final byte opacity;
    final byte heat;

    /**
     *@param color RBG
     *@param generation 0..65535
     *@param type 0..255
     *@param opacity 0..15
     *@param heat 0..15
     */
    public CellData(Color color, int generation, int type, int opacity, int heat) {
        if (generation > 65535 || generation < 0) throw new IllegalArgumentException("generation !in 0..65535");
        if (type > 255 || type < 0) throw new IllegalArgumentException("type !in 0..255");
        if (opacity > 15 || opacity < 0) throw new IllegalArgumentException("opacity !in 0..15");
        if (heat > 15 || heat < 0) throw new IllegalArgumentException("heat !in 0..15");

        this.color = color;
        this.generation = (short) (generation - Short.MAX_VALUE);
        this.type = (byte) (type - Byte.MAX_VALUE);
        this.opacity = (byte) opacity;
        this.heat = (byte) heat;
    }

    public Color getColor() {
        return color;
    }

    public short getGeneration() {
        return generation;
    }

    public byte getType() {
        return type;
    }

    public byte getOpacity() {
        return opacity;
    }

    public byte getHeat() {
        return heat;
    }

    @Override
    public String toString() {
        return "color = " + color + "\n" +
                "generation = " + generation + "\n" +
                "type = " + type + "\n" +
                "opacity = " + opacity + "\n" +
                "heat = " + heat + "\n";
    }

    @Override
    public int hashCode() {
        int result = generation;
        result = 31 * result + type;
        result = 31 * result + opacity;
        result = 31 * result + heat;
        result = 31 * result + color.hashCode();
        return result;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (other == null || getClass() != other.getClass()) return false;

        CellData that = (CellData) other;

        if (generation != that.generation) return false;
        if (type != that.type) return false;
        if (opacity != that.opacity) return false;
        if (heat != that.heat) return false;

        return Objects.equals(color, that.color);
    }

}
