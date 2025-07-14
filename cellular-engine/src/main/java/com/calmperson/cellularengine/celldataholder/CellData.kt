package com.calmperson.cellularengine.celldataholder

import com.badlogic.gdx.graphics.Color

/**
*@param color RBG
*@param generation 0..65535
*@param type 0..255
*@param opacity 0..15
*@param heat 0..15
*/

class CellData {

    val color: Color
    val generation: Short
    val type: Byte
    val opacity: Byte
    val heat: Byte

    constructor(color: Color, generation: Int = 0, type: Int = 0, opacity: Int = 0, heat: Int = 0) {
        if (generation !in 0..65535) throw IllegalArgumentException("generation !in 0..65535")
        if (type !in 0..255) throw IllegalArgumentException("type !in 0..255")
        if (opacity !in 0..15) throw IllegalArgumentException("opacity !in 0..15")
        if (heat !in 0..15) throw IllegalArgumentException("heat !in 0..15")
        this.color = color
        this.generation = (generation - Short.MAX_VALUE).toShort()
        this.type = (type - Byte.MAX_VALUE).toByte()
        this.opacity = opacity.toByte()
        this.heat = heat.toByte()
    }

    private constructor(color: Color, generation: Short, type: Byte, opacity: Byte, heat: Byte) {
        this.color = color
        this.generation = generation
        this.type = type
        this.opacity = opacity
        this.heat = heat
    }

    companion object {
        fun CellData.pack(): Long {
            val abgr = color.toIntBits().toLong() and 0xFFFFFFFF
            val rgba = ((abgr and 0x000000FF) shl 24) or // (R) -> bits 31–24
                    ((abgr and 0x0000FF00) shl 8) or  // (G) -> bits 23–16
                    ((abgr and 0x00FF0000) shr 8) or  // (B) -> bits 15–8
                    ((abgr and 0xFF000000) shr 24)    // (A) -> bits 7–0

            return (rgba shl 32) or
                    ((generation.toLong() and 0xFFFF) shl 16) or
                    ((type.toLong() and 0xFF) shl 8) or
                    ((opacity.toLong() and 0x0F) shl 4) or
                    (heat.toLong() and 0x0F)
        }

        fun unpack(value: Long?): CellData? {
            if (value == null) return null
            val heat = (value and 0x0F).toByte()
            val opacity = ((value shr 4) and 0x0F).toByte()
            val type = ((value shr 8) and 0xFF).toByte()
            val generation = ((value shr 16) and 0xFFFF).toShort()

            val rgba = (value shr 32).toInt()

            return CellData(
                color = Color().set(rgba),
                generation = generation,
                type = type,
                opacity = opacity,
                heat = heat
            )
        }
    }

    override fun toString(): String {
        return "color = $color\n" +
                "generation = $generation\n" +
                "type = $type\n" +
                "opacity = $opacity\n" +
                "heat = $heat\n"
    }

    override fun hashCode(): Int {
        var result = generation.toInt()
        result = 31 * result + type
        result = 31 * result + opacity
        result = 31 * result + heat
        result = 31 * result + color.hashCode()
        return result
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as CellData

        if (generation != other.generation) return false
        if (type != other.type) return false
        if (opacity != other.opacity) return false
        if (heat != other.heat) return false
        if (color != other.color) return false

        return true
    }
}