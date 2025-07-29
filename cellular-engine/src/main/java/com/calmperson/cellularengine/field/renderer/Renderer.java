package com.calmperson.cellularengine.field.renderer;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.GLFrameBuffer;
import com.badlogic.gdx.math.Matrix4;
import com.calmperson.cellularengine.adapter.CoordinateAdapter;
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.doublebuffer.DoubleBufferValueProvider;
import com.calmperson.cellularengine.field.chunk.ChunkGrid;
import com.calmperson.cellularengine.field.chunk.MetaChunk;
import com.calmperson.cellularengine.field.chunk.PointChunk;
import com.calmperson.cellularengine.field.chunk.SquareChunk;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;

public abstract class Renderer {

    protected final static String U_PROJ_TRANS = "u_projTrans";

    protected final Matrix4 chunkFbProjection = new Matrix4().setToOrtho2D(0, 0, CHUNK_SIZE, CHUNK_SIZE);
    private final CoordinateAdapter coordinateAdapter = new CoordinateAdapter();
    private final Long2ObjectOpenHashMap<FrameBuffer> fbCache = new Long2ObjectOpenHashMap<>(10000);

    protected final MetaChunk metaChunk = new MetaChunk();
    protected final SquareChunk squareChunk = new SquareChunk();
    protected final PointChunk pointChunk = new PointChunk();
    protected final ChunkGrid chunkGrid = new ChunkGrid();
    protected final Texture blankTexture;

    protected final DoubleBufferValueProvider<SpatialGrid> spatialGridValueProvider;

    protected Renderer(DoubleBufferValueProvider<SpatialGrid> spatialGridValueProvider) {
        this.spatialGridValueProvider = spatialGridValueProvider;

        Pixmap blankPixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        blankPixmap.setColor(0, 0, 0, 0);
        blankPixmap.fill();
        blankTexture = new Texture(blankPixmap);
    }

    protected float getHalfWidth(float zoom) {
        float zoomedWidth = Gdx.graphics.getWidth() * zoom;
        return zoomedWidth * 0.5f;
    }

    protected float getHalfHeight(float zoom) {
        float zoomedHeight = Gdx.graphics.getHeight() * zoom;
        return zoomedHeight * 0.5f;
    }

    protected int minChunkX(float cameraX, float halfWidth, float cellSize, float chunkSize) {
        float camLeft = (cameraX - halfWidth) / cellSize;
        return (int) Math.floor(camLeft / chunkSize);
    }

    protected int maxChunkX(float cameraX, float halfWidth, float cellSize, float chunkSize) {
        float camRight = (cameraX + halfWidth) / cellSize;
        return (int) Math.floor(camRight / chunkSize);
    }

    protected  int minChunkY(float cameraY, float halfHeight, float cellSize, float chunkSize) {
        float camBottom = (cameraY - halfHeight) / cellSize;
        return (int) Math.floor(camBottom / chunkSize);
    }

    protected  int maxChunkY(float cameraY, float halfHeight, float cellSize, float chunkSize) {
        float camTop = (cameraY + halfHeight) / cellSize;
        return (int) Math.floor(camTop / chunkSize);
    }

    protected SpatialGrid getSpatialGrid() {
        return spatialGridValueProvider.getActive();
    }

    protected FrameBuffer getOrCreateFrameBuffer(int x, int y) {
        long key = coordinateAdapter.pack(x, y);
        if (fbCache.containsKey(key)) return fbCache.get(key);
        FrameBuffer fb = new FrameBuffer(Pixmap.Format.RGBA8888, CHUNK_SIZE, CHUNK_SIZE, false);
        fb.getColorBufferTexture().setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        fbCache.put(key, fb);
        return fb;
    }

    public void dispose() {
        fbCache.values().forEach(GLFrameBuffer::dispose);
        squareChunk.dispose();
        pointChunk.dispose();
        metaChunk.dispose();
        chunkGrid.dispose();
        blankTexture.dispose();
    }

}
