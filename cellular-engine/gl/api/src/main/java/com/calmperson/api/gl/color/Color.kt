package com.calmperson.api.gl.color

import kotlinx.serialization.Serializable
import kotlin.random.Random

@Serializable
class Color {

    val r: Float
    val g: Float
    val b: Float
    val a: Float

    /**
     * Creates a Color using normalized RGBA components.
     *
     * Each parameter represents a color channel as a floating-point value
     * in the range 0.0–1.0, where:
     * 0.0 means no intensity and 1.0 means full intensity.
     *
     * @param r red component (0.0–1.0)
     * @param g green component (0.0–1.0)
     * @param b blue component (0.0–1.0)
     * @param a alpha (opacity) component (0.0–1.0), where 0.0 is fully transparent and 1.0 is fully opaque
     */
    constructor(r: Float, g: Float, b: Float, a: Float) {
        this.r = r
        this.g = g
        this.b = b
        this.a = a
    }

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

        /**
         * Converts a 32-bit RGBA8888 integer into a Color object.
         *
         * The input integer is expected to store color channels in the
         * following byte order: RRGGBBAA (from most significant to least significant).
         * Each channel is extracted using bit masking and shifting,
         * then normalized from the 0–255 range to 0.0–1.0.
         *
         * @param value 32-bit integer containing packed RGBA8888 color data
         * @return Color instance with r, g, b, a components in the 0.0–1.0 range
         */

        fun rgba888ToColor(value: Int): Color {
            val r = ((value ushr 16) and 0xFF) / 255f
            val g = ((value ushr 8) and 0xFF) / 255f
            val b = (value and 0xFF) / 255f

            return Color(r, g, b, 1f)
        }

        fun rgba8888ToColor(value: Int): Color {
            val r = ((value ushr 24) and 0xFF) / 255f
            val g = ((value ushr 16) and 0xFF) / 255f
            val b = ((value ushr 8) and 0xFF) / 255f
            val a = (value and 0xFF) / 255f

            return Color(r, g, b, a)
        }

        fun argb8888ToColor(value: Int): Color {
            val a = ((value ushr 24) and 0xFF) / 255f
            val r = ((value ushr 16) and 0xFF) / 255f
            val g = ((value ushr 8) and 0xFF) / 255f
            val b = (value and 0xFF) / 255f

            return Color(r, g, b, a)
        }

        fun argb888ToColor(value: Int): Color {
            val r = ((value ushr 16) and 0xFF) / 255f
            val g = ((value ushr 8) and 0xFF) / 255f
            val b = (value and 0xFF) / 255f

            return Color(r, g, b, 1f)
        }

        fun randomColor(random: Random): Color = Color(
            r = random.nextFloat(),
            g = random.nextFloat(),
            b = random.nextFloat(),
            a = random.nextFloat()
        )

    }

    /**
     * Packs the color components into a single 32-bit integer.
     * Each channel (r, g, b, a) is assumed to be in the 0.0–1.0 range,
     * converted to 0–255, and placed into ARGB bit positions.
     *
     * Layout of the resulting integer:
     * AAAAAAAA RRRRRRRR GGGGGGGG BBBBBBBB
     */
    fun argb(): Int {
        return ((255 * a).toInt() shl 24) or ((255 * r).toInt() shl 16) or ((255 * g).toInt() shl 8) or (255 * b).toInt()
    }

    /**
     * Returns the color components as an integer array in RGBA order.
     * Each component is scaled from the 0.0–1.0 float range to 0–255.
     *
     * Result format: [red, green, blue, alpha]
     */
    fun rgba(): Int {
        return ((255 * r).toInt() shl 24) or ((255 * g).toInt() shl 16) or ((255 * b).toInt() shl 8) or (255 * a).toInt()
    }

    /**
     * Creates and returns a copy of this Color instance.
     * The new object has the same r, g, b, and a values.
     */
    fun cpy(): Color {
        return Color(r, g, b, a)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Color

        if (r != other.r) return false
        if (g != other.g) return false
        if (b != other.b) return false
        if (a != other.a) return false

        return true
    }

    override fun hashCode(): Int {
        var result = r.hashCode()
        result = 31 * result + g.hashCode()
        result = 31 * result + b.hashCode()
        result = 31 * result + a.hashCode()
        return result
    }

    override fun toString(): String = "Color(r=$r, g=$g, b=$b, a=$a)"

}