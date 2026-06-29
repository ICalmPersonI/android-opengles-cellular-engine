package com.calmperson.rule_registry.rule_view

import android.os.Parcel
import android.os.Parcelable
import android.view.View.BaseSavedState

internal class SavedState : BaseSavedState {

    var expandedNodeDomainId: Long? = null
    var displayedErrorNodeDomainId: Long? = null

    constructor(superState: Parcelable?) : super(superState)

    constructor(source: Parcel) : super(source) {
        expandedNodeDomainId = source.read()
        displayedErrorNodeDomainId= source.read()
    }

    override fun writeToParcel(out: Parcel, flags: Int) {
        super.writeToParcel(out, flags)
        expandedNodeDomainId?.let(out::writeLong)?.run { out.writeLong(NO_ID) }
        displayedErrorNodeDomainId?.let(out::writeLong)?.run { out.writeLong(NO_ID) }
    }

    private fun Parcel.read(): Long? {
        val value = readLong()
        return if (value == NO_ID) null else value
    }

    companion object {

        private const val NO_ID = -1L

        @JvmField
        val CREATOR: Parcelable.Creator<SavedState> = object : Parcelable.Creator<SavedState> {
            override fun createFromParcel(source: Parcel): SavedState {
                return SavedState(source)
            }

            override fun newArray(size: Int): Array<SavedState?> {
                return arrayOfNulls(size)
            }
        }
    }
}