package com.calmperson.cellularengine

import com.badlogic.gdx.graphics.Color
import com.calmperson.cellularengine.celldataholder.CellData
import com.calmperson.cellularengine.celldataholder.CellData.Companion.pack
import com.calmperson.cellularengine.celldataholder.CellData.Companion.unpack
import org.junit.Assert.assertThrows
import org.junit.Test
import kotlin.test.assertEquals

class CellDataTest {

    private val validInputs = listOf(
        Pair(CellData(Color.RED, generation = 0, type = 0, opacity = 0, heat = 0), -72056496673685248L),
        Pair(CellData(Color.GREEN, generation = 65535, type = 255, opacity = 15, heat = 15), 71777216425394431L),
        Pair(CellData(Color.BLUE, generation = 12345, type = 100, opacity = 1, heat = 1), 281473638393105L),
        Pair(CellData(Color.YELLOW, generation = 1, type = 1, opacity = 15, heat = 15), -280377612401921L),
        Pair(CellData(Color.CYAN, generation = 65534, type = 254, opacity = 0, heat = 15), 72057591890411279L),
        Pair(CellData(Color.MAGENTA, generation = 32767, type = 128, opacity = 10, heat = 5), -71776123356184155L),
        Pair(CellData(Color.VIOLET, generation = 100, type = 200, opacity = 5, heat = 10), -1260182164572124838L),
        Pair(CellData(Color.BROWN, generation = 42, type = 42, opacity = 3, heat = 3), -8411294740956599501L),
        Pair(CellData(Color.BLACK, generation = 0, type = 255, opacity = 15, heat = 0), 1097364242672L),
        Pair(CellData(Color.WHITE, generation = 65535, type = 0, opacity = 0, heat = 15), -2147450609L)
    )

    private val invalidInputs = listOf(
        { CellData(Color.RED, generation = -1) },                  // generation < 0
        { CellData(Color.BLUE, generation = 70000) },              // generation > 65535
        { CellData(Color.GREEN, type = -1) },                      // type < 0
        { CellData(Color.YELLOW, type = 256) },                    // type > 255
        { CellData(Color.CYAN, opacity = -1) },                    // opacity < 0
        { CellData(Color.MAGENTA, opacity = 16) },                 // opacity > 15
        { CellData(Color.LIME, heat = -1) },                       // heat < 0
        { CellData(Color.FIREBRICK, heat = 16) },                  // heat > 15
        { CellData(Color.BLACK, generation = 65536) },             // generation == 65536
        { CellData(Color.WHITE, type = 300, opacity = 20) }        // type and opacity invalid
    )

    @Test
    fun constructor_ValidCellData_AllValidInputs() {
        assertEquals(10, validInputs.size)
    }

    @Test
    fun constructor_InvalidCellData_ThrowsException() {
        invalidInputs.forEachIndexed { index, constructor ->
            assertThrows(IllegalArgumentException::class.java) {
                constructor()
            }
        }
    }

    @Test
    fun pack_ValidCellData_ReturnsValidData() {
        for ((obj, expected) in validInputs) {
            assertEquals(expected, obj.pack())
        }
    }

    @Test
    fun unpack_ValidCellData_ReturnsValidData() {
        for ((expected, _) in validInputs) {
            val packed = expected.pack()
            val unpacked = unpack(packed)
            assertEquals(expected, unpacked)
            assertEquals(expected, unpack(unpacked?.pack()))

        }
    }

}