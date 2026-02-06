package com.calmperson.render.api


interface TextBuilder {

    companion object {
        public const val CHAR_HEIGHT = 16
        public const val CHAR_WIDTH = 16
    }

    fun build(str: String): Long
    fun delete(textBufferPtr: Long)
}