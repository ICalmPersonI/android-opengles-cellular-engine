package com.calmperson.simulation.api

import com.calmperson.initial_content.InitialContent
import com.calmperson.rule.api.Rule
import java.io.File

interface SimulationManager {

    suspend fun create(
        x: Int, y: Int,
        width: Int, height: Int,
        rule: Rule, initialContent: InitialContent
    ): Long
    suspend fun get(id: Long): Simulation?
    suspend fun getAt(x: Int, y: Int): Simulation?
    suspend fun start(id: Long)
    suspend fun isRunning(id: Long): Boolean
    suspend fun stop(id: Long)
    suspend fun move(id: Long, x: Int, y: Int)
    suspend fun requestByteArray(id: Long): ByteArray?
    suspend fun releaseInputBuffers()
    suspend fun remove(id: Long)
    suspend fun putCells(x: Int, y: Int, radius: Int, cellState: UByte): Boolean
    suspend fun save(id: Long, dir: File)
    suspend fun load(id: Long, dir: File)
    suspend fun saveAll(dir: File)
    suspend fun dispose()
}