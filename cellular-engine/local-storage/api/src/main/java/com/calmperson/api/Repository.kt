package com.calmperson.api

import java.util.UUID

public interface Repository<T> {
    public fun put(obj: T)
    public fun get(id: UUID): T?
    public fun remove(id: UUID): T?
    public fun contains(id: UUID): Boolean
    public fun getAll(): List<T>
    public suspend fun save()
    public suspend fun load()
}