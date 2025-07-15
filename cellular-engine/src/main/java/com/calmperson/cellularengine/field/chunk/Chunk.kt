package com.calmperson.cellularengine.field.chunk

import com.badlogic.gdx.graphics.Mesh
import com.calmperson.cellularengine.data.celldataholder.CellDataHolder

internal interface Chunk {
    val mesh: Mesh
    fun updateMesh(cells: BooleanArray, cellDataHolder: CellDataHolder, cellSize: Float)
}