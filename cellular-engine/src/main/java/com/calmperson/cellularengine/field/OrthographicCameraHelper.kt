package com.calmperson.cellularengine.field

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.OrthographicCamera
import kotlin.math.floor

public object OrthographicCameraHelper {

   public fun OrthographicCamera.minChunkX(cellSize: Float, chunkSize: Int): Int {
        val zoomedWidth = Gdx.graphics.width * this.zoom
        val halfWidth = zoomedWidth * 0.5f
        val camLeft = (this.position.x - halfWidth) / cellSize
        return floor(camLeft / chunkSize).toInt()
   }

    public fun OrthographicCamera.maxChunkX(cellSize: Float, chunkSize: Int): Int {
        val zoomedWidth = Gdx.graphics.width * this.zoom
        val halfWidth = zoomedWidth * 0.5f
        val camRight = (this.position.x + halfWidth) / cellSize
        return floor(camRight / chunkSize).toInt()
    }

    public fun OrthographicCamera.minChunkY(cellSize: Float, chunkSize: Int): Int {
        val zoomedHeight = Gdx.graphics.height * this.zoom
        val halfHeight = zoomedHeight * 0.5f
        val camBottom = (position.y - halfHeight) / cellSize
        return floor(camBottom / chunkSize).toInt()
    }

    public fun OrthographicCamera.maxChunkY(cellSize: Float, chunkSize: Int): Int {
        val zoomedHeight = Gdx.graphics.height * this.zoom
        val halfHeight = zoomedHeight * 0.5f
        val camTop = (position.y + halfHeight) / cellSize
        return floor(camTop / chunkSize).toInt()
    }

}