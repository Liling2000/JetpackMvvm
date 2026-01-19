package com.yj.power.service

import android.bluetooth.BluetoothDevice
import android.bluetooth.le.ScanResult
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

object BleDataFlow {
    //ble指令数据分发
    private val _flow = MutableSharedFlow<BleDataBean>(extraBufferCapacity = 64)
    val flow = _flow.asSharedFlow()
    fun post(model: String?, sn: String?, data: String?) {
        _flow.tryEmit(BleDataBean(model, sn, data))
    }

    //扫描数据回调
    private val _scanResult = MutableSharedFlow<ScanResult>(extraBufferCapacity = 64)
    val scanResult = _scanResult.asSharedFlow()
    fun postScanResult(scanResult: ScanResult?) {
        scanResult?.let {
            _scanResult.tryEmit(it)
        }
    }

    //设备连接/断连状态回调
    private val _connectState = MutableSharedFlow<DeviceStateBean>(extraBufferCapacity = 64)
    val connectState = _connectState.asSharedFlow()
    fun postConnectState(device: BluetoothDevice?, state: Int) {
        Log.d("BleDataFlow", "postConnectState device is null = ${device==null}")
        device?.let {
            _connectState.tryEmit(DeviceStateBean(it, state))
        }
    }
}

data class BleDataBean(val model: String?, val sn: String?, val data: String?)
data class DeviceStateBean(val device: BluetoothDevice?, val state: Int)