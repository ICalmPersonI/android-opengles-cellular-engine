package com.calmperson.cellularengine

import com.badlogic.gdx.graphics.Color
import com.calmperson.cellularengine.celldataholder.CellData
import com.calmperson.cellularengine.celldataholder.CellData.Companion.pack
import com.calmperson.cellularengine.celldataholder.MutableCellDataHolder
import com.calmperson.cellularengine.spatialgrid.SpatialHash
import org.junit.Before
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CellDataHolderTest {

    private lateinit var holder: MutableCellDataHolder
    private lateinit var brownCell: CellData
    private lateinit var greenCell: CellData
    private lateinit var redCell: CellData

    @Before
    fun setUp() {
        holder = MutableCellDataHolder()
        brownCell = CellData(Color.BROWN, generation = 42, type = 42, opacity = 3, heat = 3)
        greenCell = CellData(Color.GREEN, generation = 65535, type = 255, opacity = 15, heat = 15)
        redCell = CellData(Color.RED, generation = 0, type = 0, opacity = 0, heat = 0)
    }

    @Test
    fun put_SingleCell_StoredCorrectly() {
        holder.put(1, 2, brownCell)
        val result = holder.get(1, 2)
        assertEquals(brownCell, result)
    }

    @Test
    fun put_MultipleCells_AllStoredCorrectly() {
        holder.put(3, 3, greenCell)
        holder.put(4, 4, redCell)
        assertEquals(greenCell, holder.get(3, 3))
        assertEquals(redCell, holder.get(4, 4))
    }

    @Test
    fun put_WithDefaultValue_StoredCorrectly() {
        holder.put(5, 6, null, greenCell)
        val result = holder.get(5, 6)
        assertEquals(greenCell, result)
    }

    @Test
    fun putRaw_PackedCell_StoredAndRetrievedCorrectly() {
        val packed = brownCell.pack()
        holder.putRaw(7, 8, packed)
        val result = holder.getRaw(7, 8)
        assertEquals(packed, result)
    }

    @Test
    fun putRaw_WithDefaultValue_UnpackedCorrectly() {
        holder.putRaw(9, 10, null, redCell)
        val result = holder.get(9, 10)
        assertEquals(redCell, result)
    }

    @Test
    fun remove_ExistingCell_CellRemoved() {
        holder.put(11, 12, brownCell)
        holder.remove(11, 12)
        val result = holder.get(11, 12)
        assertNull(result)
    }

    @Test
    fun putByHash_CellStoredCorrectly() {
        val hash = SpatialHash.packCoordinates(13, 14)
        holder.put(hash, greenCell)
        val result = holder.get(hash)
        assertEquals(greenCell, result)
    }

    @Test
    fun putByHash_WithDefault_CellStoredCorrectly() {
        val hash = SpatialHash.packCoordinates(15, 16)
        holder.put(hash, null, redCell)
        val result = holder.get(hash)
        assertEquals(redCell, result)
    }

    @Test
    fun putRawByHash_PackedStoredCorrectly() {
        val hash = SpatialHash.packCoordinates(17, 18)
        val packed = greenCell.pack()
        holder.putRaw(hash, packed)
        val result = holder.getRaw(hash)
        assertEquals(packed, result)
    }

    @Test
    fun putRawByHash_WithDefault_UnpackedCorrectly() {
        val hash = SpatialHash.packCoordinates(19, 20)
        holder.putRaw(hash, null, brownCell)
        val result = holder.get(hash)
        assertEquals(brownCell, result)
    }

    @Test
    fun removeByHash_ExistingCell_CellRemoved() {
        val hash = SpatialHash.packCoordinates(21, 22)
        holder.put(hash, redCell)
        holder.remove(hash)
        val result = holder.get(hash)
        assertNull(result)
    }

    @Test
    fun clear_HolderCleared_AllCellsRemoved() {
        holder.put(23, 24, greenCell)
        holder.put(25, 26, redCell)
        holder.clear()
        assertNull(holder.get(23, 24))
        assertNull(holder.get(25, 26))
    }

    @Test
    fun put_OverwriteExisting_ValueUpdated() {
        holder.put(27, 28, redCell)
        holder.put(27, 28, greenCell)
        val result = holder.get(27, 28)
        assertEquals(greenCell, result)
    }

    @Test
    fun get_NonExistentCoordinate_ReturnsNull() {
        val result = holder.get(99, 99)
        assertNull(result)
    }
}
