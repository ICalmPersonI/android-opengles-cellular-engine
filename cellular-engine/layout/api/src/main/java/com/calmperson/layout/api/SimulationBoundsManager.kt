package com.calmperson.layout.api

import java.io.File

interface SimulationBoundsManager : SimulationBoundsProvider {
    suspend fun create(
        id: Long,
        x: Int, y: Int,
        width: Int, height: Int,
    )
    suspend fun move(id: Long, x: Int, y: Int, width: Int = -1, height: Int = -1)
    suspend fun delete(id: Long): Boolean
    suspend fun save(dir: File)
    suspend fun load(dir: Array<File>)

    fun dispose()
}