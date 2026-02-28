package com.calmperson.api.gl.fence

import com.calmperson.api.gl.GlObject


interface Fence : GlObject {
    suspend fun isComplete(timeout: Long = 0L): Boolean
}