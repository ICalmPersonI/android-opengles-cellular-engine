package com.calmperson.cellularfieldfragment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.cellularengine.Constants.CHUNK_SIZE_LOG_2
import com.calmperson.cellularengine.ErrorBroadcast
import com.calmperson.cellularengine.StatsTracker
import com.calmperson.cellularengine.data.window.WindowRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class CellularFieldFragmentViewModel @Inject constructor(
) : ViewModel() {


    var fieldMode: FieldMode = FieldMode.MOVE
    var cellBrushSize: Int = 0

    private val _isRunning: MutableStateFlow<Boolean> = MutableStateFlow(false)

    val isRunning: StateFlow<Boolean>
        get() = _isRunning

    fun createWindow(x: Int, y: Int, width: Int, height: Int) {
        val chunkX = x shr CHUNK_SIZE_LOG_2
        val chunkY = y shr CHUNK_SIZE_LOG_2
        WindowRepository.create(chunkX , chunkY , width, height, viewModelScope)
    }

    override fun onCleared() {
        StatsTracker.clear()
        ErrorBroadcast.clear()
        super.onCleared()
    }

}