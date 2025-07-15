package com.calmperson.cellularengine.contoller

import it.unimi.dsi.fastutil.longs.Long2BooleanMap

interface UpdateController {
    fun update(hashes: LongArray)
    fun getCells(): Long2BooleanMap
}