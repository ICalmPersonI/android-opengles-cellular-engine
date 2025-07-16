package com.calmperson.cellularengine.field.renderer;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;

public class CameraBounds {

    public static int start(OrthographicCamera camera, float cellSize, int chunkSize) {
        float zoomedWidth = Gdx.graphics.getWidth() * camera.zoom;
        float zoomedHeight = Gdx.graphics.getHeight() * camera.zoom;
        float halfWidth = zoomedWidth * 0.5f;
        float halfHeight = zoomedHeight * 0.5f;

        float camStart = (camera.position.x - halfWidth) / cellSize;
        return (int) Math.floor(camStart / chunkSize);
    }

    public static int top(OrthographicCamera camera, float cellSize, int chunkSize) {
        float zoomedWidth = Gdx.graphics.getWidth() * camera.zoom;
        float zoomedHeight = Gdx.graphics.getHeight() * camera.zoom;
        float halfWidth = zoomedWidth * 0.5f;
        float halfHeight = zoomedHeight * 0.5f;

        float camTop = (camera.position.y + halfHeight) / cellSize;
        return (int) Math.floor(camTop / chunkSize);
    }

    public static int end(OrthographicCamera camera, float cellSize, int chunkSize) {
        float zoomedWidth = Gdx.graphics.getWidth() * camera.zoom;
        float zoomedHeight = Gdx.graphics.getHeight() * camera.zoom;
        float halfWidth = zoomedWidth * 0.5f;
        float halfHeight = zoomedHeight * 0.5f;

        float camEnd = (camera.position.x + halfWidth) / cellSize;
        return (int) Math.floor(camEnd / chunkSize);
    }

    public static int bottom(OrthographicCamera camera, float cellSize, int chunkSize) {
        float zoomedWidth = Gdx.graphics.getWidth() * camera.zoom;
        float zoomedHeight = Gdx.graphics.getHeight() * camera.zoom;
        float halfWidth = zoomedWidth * 0.5f;
        float halfHeight = zoomedHeight * 0.5f;

        float camBottom = (camera.position.y - halfHeight) / cellSize;
        return (int) Math.floor(camBottom / chunkSize);
    }

}
