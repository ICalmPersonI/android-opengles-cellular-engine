package com.calmperson.cellularengine.presentation.renderable;

import com.badlogic.gdx.graphics.glutils.ShaderProgram;

public interface Renderable {
    void bind(ShaderProgram shader);
    void render(ShaderProgram shader);
    void dispose();
}
