package com.calmperson.cellularengine.presentation.renderable;

import com.badlogic.gdx.graphics.GL30;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;

public class QuadMesh implements Renderable {
    
    private static final float[] VERTICES = {
            0, 0,  // v0: BL
            1, 0,  // v1: BR
            1, 1,  // v2: TR
            0, 1   // v3: TL
    };
    private static final short[] INDICES = { 0,1,3,2 };
    private static final Mesh MESH = new Mesh(
            true, 4, 4,
            new VertexAttribute(VertexAttributes.Usage.Position, 2, "a_position")
    );

    static {
        MESH.setVertices(VERTICES);
        MESH.setIndices(INDICES);
    }

    @Override
    public void bind(ShaderProgram shader) {
        MESH.bind(shader);
    }

    @Override
    public void render(ShaderProgram shader) {
        MESH.render(shader, GL30.GL_TRIANGLE_STRIP, 0, 4, false);
    }

    @Override
    public void dispose() {
        MESH.dispose();
    }

}
