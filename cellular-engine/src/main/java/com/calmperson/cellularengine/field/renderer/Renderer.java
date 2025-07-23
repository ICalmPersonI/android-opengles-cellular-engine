package com.calmperson.cellularengine.field.renderer;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.GLFrameBuffer;
import com.badlogic.gdx.math.Matrix4;
import com.calmperson.cellularengine.adapter.CoordinateAdapter;
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.doublebuffer.DoubleBufferValueProvider;
import com.calmperson.cellularengine.field.chunk.PointChunk;
import com.calmperson.cellularengine.field.chunk.SquareChunk;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;

public abstract class Renderer {

    protected final SquareChunk squareChunk = new SquareChunk();
    protected final PointChunk pointChunk = new PointChunk();

    private final CoordinateAdapter coordinateAdapter = new CoordinateAdapter();


    protected final Matrix4 fbProjection = new Matrix4().setToOrtho2D(
            0, 0, CHUNK_SIZE, CHUNK_SIZE
    );
    protected final SpriteBatch spriteBatch = new SpriteBatch();
    private final Long2ObjectOpenHashMap<FrameBuffer> fbCache = new Long2ObjectOpenHashMap<>(10000);


    protected final DoubleBufferValueProvider<SpatialGrid> spatialGridValueProvider;

    protected Renderer(DoubleBufferValueProvider<SpatialGrid> spatialGridValueProvider) {
        this.spatialGridValueProvider = spatialGridValueProvider;
    }

    private float getHalfWidth(float zoom) {
        float zoomedWidth = Gdx.graphics.getWidth() * zoom;
        return zoomedWidth * 0.5f;
    }

    private float getHalfHeight(float zoom) {
        float zoomedHeight = Gdx.graphics.getHeight() * zoom;
        return zoomedHeight * 0.5f;
    }

    protected int minChunkX(float cameraX, float zoom, float cellSize, int chunkSize) {
        float camLeft = (cameraX - getHalfWidth(zoom)) / cellSize;
        return (int) Math.floor(camLeft / chunkSize);
    }

    protected int maxChunkX(float cameraX, float zoom, float cellSize, int chunkSize) {
        float camRight = (cameraX + getHalfWidth(zoom)) / cellSize;
        return (int) Math.floor(camRight / chunkSize);
    }

    protected  int minChunkY(float cameraY, float zoom, float cellSize, int chunkSize) {
        float camBottom = (cameraY - getHalfHeight(zoom)) / cellSize;
        return (int) Math.floor(camBottom / chunkSize);
    }

    protected  int maxChunkY(float cameraY, float zoom, float cellSize, int chunkSize) {
        float camTop = (cameraY + getHalfHeight(zoom)) / cellSize;
        return (int) Math.floor(camTop / chunkSize);
    }

    protected SpatialGrid getSpatialGrid() {
        return spatialGridValueProvider.get();
    }

    protected FrameBuffer getOrCreateFrameBuffer(int x, int y) {
        long key = coordinateAdapter.pack(x, y);
        if (fbCache.containsKey(key)) return fbCache.get(key);
        FrameBuffer fb = new FrameBuffer(Pixmap.Format.RGBA8888, CHUNK_SIZE, CHUNK_SIZE, false);
        fbCache.put(key, fb);
        return fb;
    }

    protected void dispose() {
        fbCache.values().forEach(GLFrameBuffer::dispose);
        spriteBatch.dispose();
        squareChunk.dispose();
        pointChunk.dispose();
    }

}
