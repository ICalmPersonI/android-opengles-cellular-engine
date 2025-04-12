package com.calmperson.cellularautomaton.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.calmperson.cellularautomaton.view.fragment.cellularfield.CellularFieldFragmentViewModel
import javax.inject.Inject

class ViewModelFactory @Inject constructor(
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when(modelClass) {
            CellularFieldFragmentViewModel::class.java -> CellularFieldFragmentViewModel() as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}