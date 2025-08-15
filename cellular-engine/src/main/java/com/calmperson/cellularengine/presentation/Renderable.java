package com.calmperson.cellularengine.presentation;

import com.badlogic.gdx.graphics.glutils.ShaderProgram;

public interface Renderable {
    void render(ShaderProgram sp);
    void dispose();
}
