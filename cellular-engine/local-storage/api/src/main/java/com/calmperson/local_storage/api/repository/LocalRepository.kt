package com.calmperson.local_storage.api.repository

import java.io.File

interface LocalRepository<T> {
    suspend fun put(obj: T)
    suspend fun get(id: Long): T?
    suspend fun remove(id: Long): T?
    suspend fun contains(id: Long): Boolean
    suspend fun getAll(): List<T>
    suspend fun save(dir: File)
    suspend fun load(dir: Array<File>)
}