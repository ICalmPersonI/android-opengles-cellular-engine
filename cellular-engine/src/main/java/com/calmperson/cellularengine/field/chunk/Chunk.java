package com.calmperson.cellularengine.field.chunk;

import com.badlogic.gdx.graphics.Mesh;
import com.calmperson.cellularengine.data.celldataholder.CellDataHolder;

public interface Chunk {
    void updateMesh(boolean[] state, CellDataHolder cellDataHolder, float cellSize);
    Mesh getMesh();
}
