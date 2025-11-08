package com.calmperson.cellularengine.presentation.renderable;

import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;

public class Grid implements Renderable {

    private static final float[] VERTICES = {
            -1, -1, 1, -1, 1,  1, -1,  1,
    };
    private static final short[] INDICES = { 0, 1, 2, 2, 3, 0 };

    private final Mesh mesh = new Mesh(
            true, 4, 6,
            new VertexAttribute(VertexAttributes.Usage.Position, 2, "a_position")
    );


    public Grid() {
        mesh.setVertices(VERTICES);
        mesh.setIndices(INDICES);
    }

    @Override
    public void render(ShaderProgram sp) {
        mesh.render(sp, GL20.GL_TRIANGLES);
    }

    @Override
    public void dispose() {
        mesh.dispose();
    }
}
