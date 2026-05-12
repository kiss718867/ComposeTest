package com.xiaochen.composetest

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * @description:
 * @author: XiaoChen
 * @date: 2025/7/29 14:56
 */
class MainViewModel(application: Application): AndroidViewModel(application) {

    companion object {
        const val TAG = "MainViewModel"
    }

    val liveData: MutableLiveData<Int> = MutableLiveData(0)
    private val _stateFlow = MutableStateFlow(0)
    val stateFlow = _stateFlow.asStateFlow()
    val sharedFlow = MutableSharedFlow<Int>()

    fun increase() {
        liveData.postValue(liveData.value?.plus(1))
        viewModelScope.launch {
            Log.e(TAG, "increase# thread=${Thread.currentThread().name}")
            _stateFlow.tryEmit(_stateFlow.value + 1)

        }
    }

}