package com.calmperson.api.gl

interface GlObject : NativeObject {
    suspend fun bind()
}