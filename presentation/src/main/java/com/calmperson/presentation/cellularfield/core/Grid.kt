package com.calmperson.presentation.cellularfield.core

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Mesh
import com.badlogic.gdx.graphics.OrthographicCamera
import kotlin.math.ceil
import kotlin.math.floor

internal class Grid(
    val grid: Mesh,
    val border: Mesh,
    val chunkGridSize: Int,
) {
    fun updateGrid(camera: OrthographicCamera, cellSize: Float) {
        val zoomedWidth = Gdx.graphics.width * camera.zoom
        val zoomedHeight = Gdx.graphics.height * camera.zoom
        val halfWidth = zoomedWidth * 0.5f
        val halfHeight = zoomedHeight * 0.5f

        val camLeft = (camera.position.x - halfWidth) / cellSize
        val camRight = (camera.position.x + halfWidth) / cellSize
        val camBottom = (camera.position.y - halfHeight) / cellSize
        val camTop = (camera.position.y + halfHeight) / cellSize

        val minX = floor(camLeft).toInt()
        val maxX = ceil(camRight).toInt()
        val minY = floor(camBottom).toInt()
        val maxY = ceil(camTop).toInt()

        val vertexCount = (maxX - minX + 1) * 2 + (maxY - minY + 1) * 2
        val vertices = FloatArray(vertexCount * 3)
        var vIndex = 0

        for (y in minY..maxY) {
            val worldY = y * cellSize
            vertices[vIndex++] = minX * cellSize
            vertices[vIndex++] = worldY
            vertices[vIndex++] = 0f
            vertices[vIndex++] = maxX * cellSize
            vertices[vIndex++] = worldY
            vertices[vIndex++] = 0f
        }

        for (x in minX..maxX) {
            val worldX = x * cellSize
            vertices[vIndex++] = worldX
            vertices[vIndex++] = minY * cellSize
            vertices[vIndex++] = 0f
            vertices[vIndex++] = worldX
            vertices[vIndex++] = maxY * cellSize
            vertices[vIndex++] = 0f
        }

        grid.setVertices(vertices)
    }

    fun updateBorders(camera: OrthographicCamera, cellSize: Float) {
        val zoomedWidth = Gdx.graphics.width * camera.zoom
        val zoomedHeight = Gdx.graphics.height * camera.zoom
        val halfWidth = zoomedWidth * 0.5f
        val halfHeight = zoomedHeight * 0.5f

        val camLeft = (camera.position.x - halfWidth) / cellSize
        val camRight = (camera.position.x + halfWidth) / cellSize
        val camBottom = (camera.position.y - halfHeight) / cellSize
        val camTop = (camera.position.y + halfHeight) / cellSize

        val minChunkX = (floor(camLeft / chunkGridSize) * chunkGridSize).toInt()
        val maxChunkX = (ceil(camRight / chunkGridSize) * chunkGridSize).toInt()
        val minChunkY = (floor(camBottom / chunkGridSize) * chunkGridSize).toInt()
        val maxChunkY = (ceil(camTop / chunkGridSize) * chunkGridSize).toInt()

        val borderVertices = mutableListOf<Float>()

        for (y in minChunkY..maxChunkY step chunkGridSize) {
            val worldY = y * cellSize
            borderVertices.add(camLeft * cellSize)
            borderVertices.add(worldY)
            borderVertices.add(0f)
            borderVertices.add(camRight * cellSize)
            borderVertices.add(worldY)
            borderVertices.add(0f)
        }


        for (x in minChunkX..maxChunkX step chunkGridSize) {
            val worldX = x * cellSize
            borderVertices.add(worldX)
            borderVertices.add(camBottom * cellSize)
            borderVertices.add(0f)
            borderVertices.add(worldX)
            borderVertices.add(camTop * cellSize)
            borderVertices.add(0f)
        }

        border.setVertices(borderVertices.toFloatArray())
    }
}