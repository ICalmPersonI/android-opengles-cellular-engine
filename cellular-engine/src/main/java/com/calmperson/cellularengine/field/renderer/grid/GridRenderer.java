package com.calmperson.cellularengine.field.renderer.grid;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;

public abstract class GridRenderer {

    protected final Context context;

    public static class Context {
        final OrthographicCamera camera;
        final Grid grid;
        final Color color;
        final float cellSize;

        public Context(OrthographicCamera camera, Grid grid, Color color, int cellSize) {
            this.camera = camera;
            this.grid = grid;
            this.color = color;
            this.cellSize = cellSize;
        }
    }

    public GridRenderer(Context context) {
        this.context = context;
    }

    public abstract void render(ShaderProgram shader);

    protected void setUniformMatrix(ShaderProgram shader) {
        shader.bind();
        shader.setUniformMatrix("u_projTrans", context.camera.combined);
    }

    protected void renderGrid(ShaderProgram shader, float alpha, float lineWidth) {
        float r = context.color.r;
        float g = context.color.g;
        float b = context.color.b;
        context.grid.updateGrid(context.camera);
        shader.setUniformf("u_color", r, g, b, alpha);
        Gdx.gl.glLineWidth(lineWidth);
        context.grid.renderGrid(shader);
    }

    protected void renderChunkBorders(ShaderProgram shader, float alpha, float lineWidth) {
        float r = context.color.r;
        float g = context.color.g;
        float b = context.color.b;
        context.grid.updateBorders(context.camera);
        shader.setUniformf("u_color", r, g, b, alpha);
        Gdx.gl.glLineWidth(lineWidth);
        context.grid.renderBorders(shader);
    }

    public static class Full extends GridRenderer {

        public static final float MAX_CAMERA_ZOOM = 3f;
        private static final float CELL_COLOR_ALPHA = 0.2f;
        private static final float CELL_LINE_WIDTH = 1f;
        private static final float CHUNK_COLOR_ALPHA = 0.8f;
        private static final float CHUNK_LINE_WIDTH = 1.3f;

        public Full(Context context) {
            super(context);
        }

        @Override
        public void render(ShaderProgram shader) {
            setUniformMatrix(shader);
            renderGrid(shader, CELL_COLOR_ALPHA, CELL_LINE_WIDTH);
            renderChunkBorders(shader, CHUNK_COLOR_ALPHA, CHUNK_LINE_WIDTH);
        }
    }

    public static class OnlyBorders extends GridRenderer {

        public static final float MAX_CAMERA_ZOOM = 6f;
        private static final float COLOR_ALPHA = 0.4f;
        private static final float LINE_WIDTH = 1f;

        public OnlyBorders(Context context) {
            super(context);
        }

        @Override
        public void render(ShaderProgram shader) {
            setUniformMatrix(shader);
            renderChunkBorders(shader, COLOR_ALPHA, LINE_WIDTH);
        }
    }

    public static class None extends GridRenderer {

        public None(Context context) {
            super(context);
        }

        @Override
        public void render(ShaderProgram shader) { }
    }

}
