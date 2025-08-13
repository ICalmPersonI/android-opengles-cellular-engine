package com.calmperson.cellularengine.presentation.chunk;

import com.badlogic.gdx.graphics.glutils.ShaderProgram;

public interface Chunk {
    void render(ShaderProgram sp);
    void dispose();
}
