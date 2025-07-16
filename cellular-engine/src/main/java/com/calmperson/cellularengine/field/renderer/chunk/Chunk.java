package com.calmperson.cellularengine.field.renderer.chunk;

import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.calmperson.cellularengine.data.celldataholder.CellDataHolder;

public interface Chunk {
    void update(boolean[] cells, CellDataHolder cellDataHolder, float cellSize);
    void render(ShaderProgram shader);
    void clear();
}
