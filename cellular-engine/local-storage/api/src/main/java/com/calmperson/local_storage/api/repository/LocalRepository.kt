package com.calmperson.local_storage.api.repository

import java.io.File

interface LocalRepository<T> {
    val version: Int
    suspend fun put(obj: T)
    suspend fun get(id: Long): T?
    suspend fun remove(id: Long): T?
    suspend fun contains(id: Long): Boolean
    suspend fun getAll(): List<T>
    suspend fun save(id: Long, dir: File): Result<Unit>
    suspend fun load(id: Long, dir: File): Result<Unit>

}