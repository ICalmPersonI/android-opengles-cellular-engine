package com.calmperson.cellularengine.presentation.renderer;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.adapter.CoordinateAdapter.pack;
import static com.calmperson.cellularengine.presentation.CellularField.CELL_SIZE;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.GLFrameBuffer;
import com.badlogic.gdx.math.Matrix4;
import com.calmperson.cellularengine.presentation.frame.LineFrame;
import com.calmperson.cellularengine.presentation.frame.ShapeFrame;
import com.calmperson.cellularengine.presentation.chunk.ChunkGrid;
import com.calmperson.cellularengine.presentation.chunk.MetaChunk;
import com.calmperson.cellularengine.presentation.chunk.PointChunk;
import com.calmperson.cellularengine.presentation.chunk.SquareChunk;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;

public abstract class Renderer {

    protected final static String U_PROJ_TRANS = "u_projTrans";

    protected final Matrix4 chunkFrameBufferProjection = new Matrix4().setToOrtho2D(0, 0, CHUNK_SIZE, CHUNK_SIZE);
    private final Long2ObjectOpenHashMap<FrameBuffer> fbCache = new Long2ObjectOpenHashMap<>(10000);

    protected final MetaChunk metaChunk = new MetaChunk();
    protected final SquareChunk squareChunk = new SquareChunk();
    protected final PointChunk pointChunk = new PointChunk();
    protected final ChunkGrid chunkGrid = new ChunkGrid();

    protected final ShapeFrame shapeFrame = new ShapeFrame();
    protected final LineFrame lineFrame = new LineFrame();

    protected final Texture blankTexture;


    protected int minChunkX;
    protected int minChunkY;
    protected int maxChunkY;
    protected int maxChunkX;

    protected Renderer() {
        Pixmap blankPixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        blankPixmap.setColor(0, 0, 0, 0);
        blankPixmap.fill();
        blankTexture = new Texture(blankPixmap);
    }

    public void calculateVisibleChunksBounds(float cameraX, float cameraY, float zoom) {
        float haftWidth = getHalfWidth(zoom);
        float halfHeight = getHalfHeight(zoom);
        minChunkX = minChunkX(cameraX, haftWidth);
        maxChunkX = maxChunkX(cameraX, haftWidth);
        minChunkY = minChunkY(cameraY, halfHeight);
        maxChunkY = maxChunkY(cameraY, halfHeight);
    }

    private float getHalfWidth(float zoom) {
        float zoomedWidth = Gdx.graphics.getWidth() * zoom;
        return zoomedWidth * 0.5f;
    }

    private float getHalfHeight(float zoom) {
        float zoomedHeight = Gdx.graphics.getHeight() * zoom;
        return zoomedHeight * 0.5f;
    }

    private int minChunkX(float cameraX, float halfWidth) {
        float camLeft = (cameraX - halfWidth) / CELL_SIZE;
        return (int) Math.floor(camLeft / CHUNK_SIZE);
    }

    private int maxChunkX(float cameraX, float halfWidth) {
        float camRight = (cameraX + halfWidth) / CELL_SIZE;
        return (int) Math.floor(camRight / CHUNK_SIZE);
    }

    private  int minChunkY(float cameraY, float halfHeight) {
        float camBottom = (cameraY - halfHeight) / CELL_SIZE;
        return (int) Math.floor(camBottom / CHUNK_SIZE);
    }

    private  int maxChunkY(float cameraY, float halfHeight) {
        float camTop = (cameraY + halfHeight) / CELL_SIZE;
        return (int) Math.floor(camTop / CHUNK_SIZE);
    }

    protected FrameBuffer getOrCreateFrameBuffer(int chunkX, int chunkY) {
        long key = pack(chunkX, chunkY);
        if (fbCache.containsKey(key)) return fbCache.get(key);
        FrameBuffer fb = new FrameBuffer(Pixmap.Format.RGBA8888, CHUNK_SIZE, CHUNK_SIZE, false);
        fb.getColorBufferTexture().setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        fbCache.put(key, fb);
        return fb;
    }

    protected FrameBuffer getFrameBufferOrNull(int chunkX, int chunkY) {
        long key = pack(chunkX, chunkY);
        if (fbCache.containsKey(key)) return fbCache.get(key);
        return null;
    }

    public void dispose() {
        fbCache.values().forEach(GLFrameBuffer::dispose);

        squareChunk.dispose();
        pointChunk.dispose();
        metaChunk.dispose();
        chunkGrid.dispose();

        shapeFrame.dispose();
        lineFrame.dispose();

        blankTexture.dispose();
    }

}
