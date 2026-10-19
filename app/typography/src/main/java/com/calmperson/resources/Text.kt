package com.calmperson.resources

import android.content.Context
import androidx.annotation.StringRes

sealed class Text {
    data class String(val value: kotlin.String) : Text()

    class StringResource(
        @param:StringRes val resId: Int,
        vararg val args: Any
    ) : Text() {

        override fun hashCode(): Int = 31 * resId + args.contentHashCode()

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (javaClass != other?.javaClass) return false

            other as StringResource

            if (resId != other.resId) return false
            if (!args.contentEquals(other.args)) return false

            return true
        }
    }


    fun asString(context: Context): kotlin.String {
        return when (this) {
            is String -> value
            is StringResource -> context.getString(resId, *args)
        }
    }

}