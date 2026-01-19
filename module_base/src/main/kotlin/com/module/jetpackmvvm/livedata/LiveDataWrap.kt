package com.module.jetpackmvvm.livedata

import androidx.lifecycle.SavedStateHandle


/**
All rights Reserved
@description： liveData包装类
@modifiedBy：
 */

class LiveDataWrap<T>(
    private var stateHandle: SavedStateHandle,
    private var stateKey: String,
    private var defaultValue: T,
) {
    val liveData = buildLiveData<T>()
    var value: T
        get() = getValue(stateKey, defaultValue)
        set(value) = setValue(stateKey, liveData, value)

    /** 公共读取*/
    private fun <T> getValue(stateKey: String, defaultValue: T): T {
        return stateHandle.get<T>(stateKey) ?: defaultValue
    }

    /** 公共设置*/
    private fun <T> setValue(stateKey: String, unPeekLiveData: UnPeekLiveData<T>, value: T) {
        stateHandle.set(stateKey, value)
        unPeekLiveData.postValue(value)
    }

    /** 创建liveData*/
    private fun <T> buildLiveData(): UnPeekLiveData<T> {
        return UnPeekLiveData.Builder<T>().create()
    }


}