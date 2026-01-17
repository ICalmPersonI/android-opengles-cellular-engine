package com.calmperson.api.gl

interface GlObject {
    val handle: Long
    suspend fun bind()
    suspend fun destroy()
}

public inline fun <reified T : GlObject> GlObject.assertInitialized() {
    if (handle == -1L) {
        val name = T::class.simpleName
        throw IllegalStateException("$name has not been initialized.")
    }
}
