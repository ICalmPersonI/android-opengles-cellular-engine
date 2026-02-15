package com.calmperson.api.gl.color

class Color(
    private var _r: Float,
    private var _g: Float,
    private var _b: Float,
    private var _a: Float
) {

    val r: Float
        get() = _r
    val g: Float
        get() = _g
    val b: Float
        get() = _b
    val a: Float
        get() = _a

    companion object {
        val TRANSPARENT = Color(0f, 0f, 0f, 0f)

        val WHITE = Color(1f, 1f, 1f, 1f)
        val LIGHT_GRAY = rgba8888ToColor(0xbfbfbfff.toInt())
        val GRAY = rgba8888ToColor(0x7f7f7fff.toInt())
        val DARK_GRAY = rgba8888ToColor(0x3f3f3fff.toInt())
        val BLACK = Color(0f, 0f, 0f, 1f)

        val BLUE = Color(0f, 0f, 1f, 1f)
        val NAVY = Color(0f, 0f, 0.5f, 1f)
        val ROYAL = rgba8888ToColor(0x4169e1ff.toInt())
        val SLATE = rgba8888ToColor(0x708090ff.toInt())
        val SKY = rgba8888ToColor(0x87ceebff.toInt())
        val CYAN = Color(0f, 1f, 1f, 1f)
        val TEAL = Color(0f, 0.5f, 0.5f, 1f)

        val GREEN = rgba8888ToColor(0x00ff00ff.toInt())
        val CHARTREUSE = rgba8888ToColor(0x7fff00ff.toInt())
        val LIME = rgba8888ToColor(0x32cd32ff.toInt())
        val FOREST = rgba8888ToColor(0x228b22ff.toInt())
        val OLIVE = rgba8888ToColor(0x6b8e23ff.toInt())

        val YELLOW = rgba8888ToColor(0xffff00ff.toInt())
        val GOLD = rgba8888ToColor(0xffd700ff.toInt())
        val GOLDENROD = rgba8888ToColor(0xdaa520ff.toInt())
        val ORANGE = rgba8888ToColor(0xffa500ff.toInt())

        val BROWN = rgba8888ToColor(0x8b4513ff.toInt())
        val TAN = rgba8888ToColor(0xd2b48cff.toInt())
        val FIREBRICK = rgba8888ToColor(0xb22222ff.toInt())

        val RED = rgba8888ToColor(0xff0000ff.toInt())
        val SCARLET = rgba8888ToColor(0xff341cff.toInt())
        val CORAL = rgba8888ToColor(0xff7f50ff.toInt())
        val SALMON = rgba8888ToColor(0xfa8072ff.toInt())
        val PINK = rgba8888ToColor(0xff69b4ff.toInt())
        val MAGENTA = Color(1f, 0f, 1f, 1f)

        val PURPLE = rgba8888ToColor(0xa020f0ff.toInt())
        val VIOLET = rgba8888ToColor(0xee82eeff.toInt())
        val MAROON = rgba8888ToColor(0xb03060ff.toInt())

        fun rgba8888ToColor(value: Int): Color {
            val r = ((value and 0xff000000.toInt()) ushr 24) / 255f
            val g = ((value and 0x00ff0000) ushr 16) / 255f
            val b = ((value and 0x0000ff00) ushr 8) / 255f
            val a = ((value and 0x000000ff)) / 255f

            return Color(r, g, b, a)
        }

    }

    fun toIntBits(): Int {
        return ((255 * a).toInt() shl 24) or ((255 * b).toInt() shl 16) or ((255 * g).toInt() shl 8) or (255 * r).toInt()
    }

    fun rgba(): IntArray {
        return intArrayOf((255 * r).toInt(), (255 * g).toInt(), (255 * b).toInt(), (255 * a).toInt())
    }

    fun cpy(): Color {
        return Color(r, g, b, a)
    }

}