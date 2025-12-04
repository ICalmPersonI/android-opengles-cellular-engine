package com.calmperson.core.cellstate;

import com.calmperson.api.cellstate.Color;

public class ColorImpl implements Color {

    public static final ColorImpl TRANSPARENT = new ColorImpl(0, 0, 0, 0);

    public static final ColorImpl WHITE = new ColorImpl(1, 1, 1, 1);
    public static final ColorImpl LIGHT_GRAY = new ColorImpl(0xbfbfbfff);
    public static final ColorImpl GRAY = new ColorImpl(0x7f7f7fff);
    public static final ColorImpl DARK_GRAY = new ColorImpl(0x3f3f3fff);
    public static final ColorImpl BLACK = new ColorImpl(0, 0, 0, 1);

    public static final ColorImpl CLEAR = new ColorImpl(0, 0, 0, 0);

    public static final ColorImpl BLUE = new ColorImpl(0, 0, 1, 1);
    public static final ColorImpl NAVY = new ColorImpl(0, 0, 0.5f, 1);
    public static final ColorImpl ROYAL = new ColorImpl(0x4169e1ff);
    public static final ColorImpl SLATE = new ColorImpl(0x708090ff);
    public static final ColorImpl SKY = new ColorImpl(0x87ceebff);
    public static final ColorImpl CYAN = new ColorImpl(0, 1, 1, 1);
    public static final ColorImpl TEAL = new ColorImpl(0, 0.5f, 0.5f, 1);

    public static final ColorImpl GREEN = new ColorImpl(0x00ff00ff);
    public static final ColorImpl CHARTREUSE = new ColorImpl(0x7fff00ff);
    public static final ColorImpl LIME = new ColorImpl(0x32cd32ff);
    public static final ColorImpl FOREST = new ColorImpl(0x228b22ff);
    public static final ColorImpl OLIVE = new ColorImpl(0x6b8e23ff);

    public static final ColorImpl YELLOW = new ColorImpl(0xffff00ff);
    public static final ColorImpl GOLD = new ColorImpl(0xffd700ff);
    public static final ColorImpl GOLDENROD = new ColorImpl(0xdaa520ff);
    public static final ColorImpl ORANGE = new ColorImpl(0xffa500ff);

    public static final ColorImpl BROWN = new ColorImpl(0x8b4513ff);
    public static final ColorImpl TAN = new ColorImpl(0xd2b48cff);
    public static final ColorImpl FIREBRICK = new ColorImpl(0xb22222ff);

    public static final ColorImpl RED = new ColorImpl(0xff0000ff);
    public static final ColorImpl SCARLET = new ColorImpl(0xff341cff);
    public static final ColorImpl CORAL = new ColorImpl(0xff7f50ff);
    public static final ColorImpl SALMON = new ColorImpl(0xfa8072ff);
    public static final ColorImpl PINK = new ColorImpl(0xff69b4ff);
    public static final ColorImpl MAGENTA = new ColorImpl(1, 0, 1, 1);

    public static final ColorImpl PURPLE = new ColorImpl(0xa020f0ff);
    public static final ColorImpl VIOLET = new ColorImpl(0xee82eeff);
    public static final ColorImpl MAROON = new ColorImpl(0xb03060ff);

    private float r, g, b, a;

    public ColorImpl(float r, float g, float b, float a) {
        this.r = r;
        this.g = g;
        this.b = b;
        this.a = a;
    }

    public ColorImpl(int rgba8888) {
        rgba8888ToColor(this, rgba8888);
    }

    public ColorImpl cpy() {
        return new ColorImpl(r, g, b, a);
    }

    public static void rgba8888ToColor(ColorImpl color, int value) {
        color.r = ((value & 0xff000000) >>> 24) / 255f;
        color.g = ((value & 0x00ff0000) >>> 16) / 255f;
        color.b = ((value & 0x0000ff00) >>> 8) / 255f;
        color.a = ((value & 0x000000ff)) / 255f;
    }

    @Override
    public float getA() {
        return a;
    }

    @Override
    public float getR() {
        return r;
    }

    @Override
    public float getG() {
        return g;
    }

    @Override
    public float getB() {
        return b;
    }
}
