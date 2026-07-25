package com.calmperson.resources

import android.content.Context
import androidx.annotation.StringRes

sealed class Text {
    data class String(val value: kotlin.String) : Text()

    class StringResource(
        @param:StringRes val resId: Int,
        vararg val args: Any
    ) : Text()

    fun asString(context: Context): kotlin.String {
        return when (this) {
            is String -> value
            is StringResource -> context.getString(resId, *args)
        }
    }
}