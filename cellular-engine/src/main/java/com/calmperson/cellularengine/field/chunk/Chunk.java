package com.calmperson.cellularengine.field.chunk;

import com.badlogic.gdx.graphics.glutils.ShaderProgram;

public interface Chunk {
    void render(ShaderProgram shader);
    void dispose();
}
