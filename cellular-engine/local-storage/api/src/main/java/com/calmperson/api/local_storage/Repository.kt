package com.calmperson.api.local_storage

import java.io.File

interface Repository<T> {
    fun put(obj: T)
    fun get(id: Long): T?
    fun remove(id: Long): T?
    fun contains(id: Long): Boolean
    fun getAll(): List<T>
    fun save(dir: File)
    fun load(dir: Array<File>)
}