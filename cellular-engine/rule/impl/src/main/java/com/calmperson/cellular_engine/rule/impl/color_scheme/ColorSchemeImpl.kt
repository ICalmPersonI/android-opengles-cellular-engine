package com.calmperson.cellular_engine.rule.impl.color_scheme

import com.calmperson.api.gl.color.Color
import com.calmperson.cellular_engine.rule.api.color_scheme.ColorScheme
import com.calmperson.cellular_engine.rule.compiler.api.RuleDefinition
import kotlin.random.Random


/**
 * A color lookup table for a bit-packed state structure.
 *
 * Each combination of dimension values maps to exactly one Color.
 *
 * The actual colors are stored in one flat array. Slices do not create
 * a new array; they create a view over the same array by fixing the
 * leading dimensions and changing baseIndex.
 *
 * Example:
 *     tree    = 1 bit
 *     burning = 1 bit
 *     age     = 4 bits
 *
 * gives 2^(1 + 1 + 4) = 64 possible states.
 */
class ColorSchemeImpl(
    private val bits: IntArray,
    private val bitOffsets: IntArray,
    private val baseIndex: Int = 0,
    private val flatArray: Array<Color>,
) : ColorScheme {

    /**
     * Creates a complete ColorScheme from a CellStateStruct.
     *
     * The struct defines how many dimensions exist, how many bits each
     * dimension uses, and where those bits are located in the packed state.
     *
     * The backing array contains one entry for every possible combination
     * of field values:
     *
     *     number of entries = 2 ^ total number of bits
     *
     * Example:
     *     tree    = 1 bit
     *     burning = 1 bit
     *     age     = 4 bits
     *
     *     total bits = 6
     *     array size = 2^6 = 64
     *
     * Initially every entry is Color.TRANSPARENT.
     */
    constructor(struct: RuleDefinition.Struct) : this(
        bits = struct.fields.map { it.bits }.toIntArray(),
        bitOffsets = struct.fields.map { it.offset }.toIntArray(),
        flatArray = Array(1 shl struct.fields.sumOf { it.bits }) { Color.TRANSPARENT }
    )

    override operator fun get(vararg indices: Int): Color = flatArray[indexOf(indices)]

    operator fun set(vararg indices: Int, value: Color) {
        flatArray[indexOf(indices)] = value
    }

    /**
     * Converts logical dimension values into a physical index in flatArray.
     *
     * The index is built by placing every dimension value at its
     * corresponding bit offset.
     *
     * Example:
     *
     *     tree    = 1, offset = 0
     *     burning = 0, offset = 1
     *     age     = 5, offset = 2
     *
     *     index = baseIndex
     *           + (1 << 0)
     *           + (0 << 1)
     *           + (5 << 2)
     */
    private fun indexOf(indices: IntArray): Int {
        if (indices.size != bits.size) {
            throw IllegalStateException("Expected ${bits.size} dimensions, but got ${indices.size}.")
        }

        var index = baseIndex

        for (i in indices.indices) {
            val value = indices[i]
            val dimensionSize = 1 shl bits[i]

            if (value !in 0 until dimensionSize) {
                throw IllegalStateException("Index $i=$value is out of bounds. Expected a value in 0..${dimensionSize - 1}.")
            }

            index += value shl bitOffsets[i]
        }

        return index
    }

    /**
     * Creates a view with the leading dimensions fixed.
     *
     * Example:
     *
     *     [tree, burning, age]
     *
     *     slice(1, 0)
     *
     * becomes:
     *
     *     [age]
     *
     * The backing array is not copied.
     */
    fun slice(vararg indices: Int): ColorSchemeImpl {
        if (indices.size >= bits.size) {
            throw IllegalStateException("The number of slice indices must be less than the number of dimensions.")
        }

        var newBaseIndex = baseIndex

        for (i in indices.indices) {
            val value = indices[i]
            val dimensionSize = 1 shl bits[i]

            if (value !in 0 until dimensionSize) {
                throw IllegalStateException("Index $i=$value is out of bounds. Expected a value in 0..${dimensionSize - 1}.")
            }

            newBaseIndex += value shl bitOffsets[i]
        }

        return ColorSchemeImpl(
            bits = bits.copyOfRange(indices.size, bits.size),
            bitOffsets = bitOffsets.copyOfRange(indices.size, bitOffsets.size),
            baseIndex = newBaseIndex,
            flatArray = flatArray
        )
    }

    /**
     * Fills the current view with a linear gradient.
     *
     * 'i' is a linear ordinal from 0 to size - 1. It is NOT a dimension
     * index, so it cannot be passed directly to indexOf().
     *
     * The ordinal is decoded back into dimension values before indexOf()
     * converts them into the physical flatArray index.
     *
     * The first dimension changes fastest, matching the bit-packed layout.
     */
    fun gradient(vararg colors: Color) {
        val size = size()
        val indices = IntArray(bits.size)

        for (i in 0 until size) {
            var value = i

            // Decode the linear ordinal into dimension values.
            // The first dimension occupies the least significant bits,
            // therefore it changes fastest.
            for (dimension in bits.indices) {
                val dimensionSize = 1 shl bits[dimension]

                indices[dimension] = value % dimensionSize
                value /= dimensionSize
            }

            flatArray[indexOf(indices)] = lerp(
                colors = colors,
                t = if (size <= 1) { 0f } else { i.toFloat() / (size - 1) }
            )
        }
    }

    private fun lerp(vararg colors: Color, t: Float): Color {
        if (colors.isEmpty()) throw IllegalArgumentException()

        if (colors.size == 1) return colors.first()

        val clampedT = t.coerceIn(0f, 1f)
        if (clampedT == 1f) return colors.last()

        val segments = colors.size - 1

        val scaledT = clampedT * segments

        val startIndex = scaledT.toInt()

        val fraction = scaledT - startIndex

        val c1 = colors[startIndex]
        val c2 = colors[startIndex + 1]

        return Color(
            r = c1.r + (c2.r - c1.r) * fraction,
            g = c1.g + (c2.g - c1.g) * fraction,
            b = c1.b + (c2.b - c1.b) * fraction,
            a = c1.a + (c2.a - c1.a) * fraction
        )
    }

    /**
     * Fills the current view with [color].
     *
     * 'i' is a linear ordinal from 0 to size - 1. It is NOT a dimension
     * index, so it cannot be passed directly to indexOf().
     *
     * The ordinal is decoded back into dimension values before indexOf()
     * converts them into the physical flatArray index.
     *
     * The first dimension changes fastest, matching the bit-packed layout.
     */
    fun fill(color: Color) {
        val size = size()
        val indices = IntArray(bits.size)

        for (i in 0 until size) {
            var value = i

            // Decode the linear ordinal into dimension values.
            // The first dimension occupies the least significant bits,
            // therefore it changes fastest.
            for (dimension in bits.indices) {
                val dimensionSize = 1 shl bits[dimension]

                indices[dimension] = value % dimensionSize
                value /= dimensionSize
            }

            flatArray[indexOf(indices)] = color
        }
    }

    /**
     * Fills the current view with random colors.
     *
     * 'i' is a linear ordinal from 0 to size - 1. It is NOT a dimension
     * index, so it cannot be passed directly to indexOf().
     *
     * The ordinal is decoded back into dimension values before indexOf()
     * converts them into the physical flatArray index.
     *
     * The first dimension changes fastest, matching the bit-packed layout.
     */
    fun randomColors(seed: Int) {
        val size = size()
        val indices = IntArray(bits.size)

        val random = Random(seed)

        for (i in 0 until size) {
            var value = i

            // Decode the linear ordinal into dimension values.
            // The first dimension occupies the least significant bits,
            // therefore it changes fastest.
            for (dimension in bits.indices) {
                val dimensionSize = 1 shl bits[dimension]

                indices[dimension] = value % dimensionSize
                value /= dimensionSize
            }

            flatArray[indexOf(indices)] = Color.randomColor(random)
        }
    }

    /**
     * Number of possible states represented by the current view.
     *
     * Each bit doubles the number of possible combinations:
     *
     *     size = 2 ^ sum(bits)
     *
     * For a slice, only the remaining dimensions are included.
     */
    fun size(): Int = 1 shl bits.sum()


    override fun getColors(): List<Color> = flatArray.map(Color::cpy)

    override fun getAsArgb(): List<Int> = flatArray.map(Color::argb)

    override fun getAsRgba(): List<Int> = flatArray.map(Color::rgba)

    override fun copy(): ColorScheme = ColorSchemeImpl(
        bits = bits.copyOf(),
        bitOffsets = bitOffsets.copyOf(),
        baseIndex = baseIndex,
        flatArray = Array(flatArray.size) { flatArray[it].cpy() }
    )

}