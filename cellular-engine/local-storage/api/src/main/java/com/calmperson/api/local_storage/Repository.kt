package com.calmperson.api.local_storage

import java.io.File
import java.util.UUID

public interface Repository<T> {
    public fun put(obj: T)
    public fun get(id: UUID): T?
    public fun remove(id: UUID): T?
    public fun contains(id: UUID): Boolean
    public fun getAll(): List<T>
    public fun save(dir: File)
    public fun load(dir: Array<File>)
}