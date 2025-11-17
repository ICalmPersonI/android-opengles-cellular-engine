package com.calmperson.cellularengine.presentation.renderable;

import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;

public class SimulationFrame implements Renderable {

    private static final float[] VERTICES = {
             0, 0,   0,   // outer BL
             1, 0,   0,   // outer BR
             1, 1,   0,   // outer TR
             0, 1,   0,   // outer TL

             0, 0,   1,   // inner BL
             1, 0,   1,   // inner BR
             1, 1,   1,   // inner TR
             0, 1,   1,   // inner TL
    };

    private static final short[] INDICES = {
            0,1,4,
            1,5,4,

            1,2,5,
            2,6,5,

            2,3,6,
            3,7,6,

            3,0,7,
            0,4,7
    };

    private static final Mesh MESH = new Mesh(
            true,
            8, 24,
            new VertexAttribute(VertexAttributes.Usage.Position, 2, "a_position"),
            new VertexAttribute(VertexAttributes.Usage.Generic, 1, "a_edgeFlag")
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
        MESH.render(shader, GL20.GL_TRIANGLES, 0, 24, false);
    }

    @Override
    public void dispose() {
        MESH.dispose();
    }
}
