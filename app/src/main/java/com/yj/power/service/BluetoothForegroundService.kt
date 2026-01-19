package com.yj.power.service

import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.bluetooth.BluetoothDevice
import android.bluetooth.le.ScanResult
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.util.Log
import androidx.core.content.ContextCompat
import com.liling.ble.callback.BleScanDeviceCallBack
import com.liling.ble.constant.DeviceConstant.BleUuidKey.NOTIFY_CHARACTERRISTIC_UUID_KEY
import com.liling.ble.constant.DeviceConstant.BleUuidKey.SERVICE_UUID_KEY
import com.liling.ble.constant.DeviceConstant.BleUuidKey.WRITE_CHARACTERRISTIC_UUID_KEY
import com.liling.ble.listener.BleDataListener
import com.liling.ble.manager.Ble
import com.liling.ble.utils.BleUtils
import com.module.jetpackmvvm.constant.DeviceConstant.Companion.DEVICE_NOTIFY_UUID
import com.module.jetpackmvvm.constant.DeviceConstant.Companion.DEVICE_SERVICE_UUID
import com.module.jetpackmvvm.constant.DeviceConstant.Companion.DEVICE_WRITE_UUID
import com.module.jetpackmvvm.util.AppState
import com.yj.power.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class BluetoothForegroundService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    private val TAG = "BluetoothService"
    private val CHANNEL_ID = "ble_channel"
    private val CHANNEL_NAME = "BLE Service"
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var scanJob: Job? = null
    private var isScanning = false

    companion object {
        const val KEY_CMD = "key_cmd"
        const val ACTION_START_SCAN = "action_start_scan"
        const val ACTION_STOP_SCAN = "action_stop_scan"

        //启动service
        fun startBleService(activity: Activity) {
            activity.startForegroundService(
                Intent(activity, BluetoothForegroundService::class.java)
            )
        }

        //开始/结束扫描等一些蓝牙操作调用这个方法来统一管理
        fun requestBleAction(context: Context, action: String) {
            val intent = Intent(context, BluetoothForegroundService::class.java)
            intent.putExtra(KEY_CMD, action)
            context.startForegroundService(intent)
        }
    }

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "onCreate")
        startForeground()
        initBleListener()
        initBleManager()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        intent?.let {
            val action = it.getStringExtra(KEY_CMD)
            Log.d(TAG, "onStartCommand action = $action")
            when (action) {
                ACTION_START_SCAN -> {
                    //开始扫描设备
                    startLoopScan()
                }

                ACTION_STOP_SCAN -> {
                    //停止扫描设备
                    stopLoopScan()
                }
            }
        }
        return super.onStartCommand(intent, flags, startId)
    }


    private fun startForeground() {
        val channel = NotificationChannel(
            CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_LOW
        )
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)

        val notification = Notification.Builder(this, CHANNEL_ID).setContentTitle("DEMO")
            .setContentText("设备连接保护中").setSmallIcon(R.mipmap.ic_launcher).build()

        startForeground(1, notification)
    }

    /**
     * 开始循环扫描
     */
    private fun startLoopScan() {
        Log.d(TAG, "startLoopScan")

        if (scanJob != null) return

        scanJob = serviceScope.launch {
            while (isActive) {
                Log.d(TAG, "startLoopScan ${AppState.isAppForeground}")
                if (AppState.isAppForeground) {
                    startScanInternal()
                }
                delay(8000)
                stopScanInternal()
                delay(2000)
            }
        }
    }

    /**
     * 结束循环扫描
     */
    private fun stopLoopScan() {
        scanJob?.cancel()
        scanJob = null
        stopScanInternal()
    }

    /**
     * 开始单次扫描
     */
    private fun startScanInternal() {
        if (isScanning) return

        if (AppState.isAppForeground) {
            Ble.getBleApi().scanDevice("Bowie MH1")
        }
        isScanning = true
    }

    /**
     * 结束单次扫描
     */
    private fun stopScanInternal() {
        if (!isScanning) return
        Ble.getBleApi().stopScanDelay(false)
        isScanning = false
    }

    override fun onDestroy() {
        super.onDestroy()
        stopLoopScan()
        serviceScope.cancel()
    }

    private fun initBleListener() {
        //ble设备连接、断连、指令交互回调
        Ble.getBleApi().setOnBleDataListener(object : BleDataListener {
            override fun onBleNotify(device: BluetoothDevice?, bytes: ByteArray?) {
                val data = BleUtils.byte2hex(bytes)
                val model = device?.name
                val sn = device?.address
                BleDataFlow.post(model, sn, data)

                Log.d(TAG, "onBleNotify deviceInfo = $model--$sn, data = $data")
            }

            override fun sendConnectState(device: BluetoothDevice?, state: Int) {
                Log.d(TAG, "sendConnectState name = ${device?.name}, state = $state")
                BleDataFlow.postConnectState(device, state)
            }

            override fun sendWriteMsg(device: BluetoothDevice?, state: Int) {

            }

            override fun mtuResponse(device: String?, p1: Int, p2: Int) {

            }

            override fun onRssiResponse(p0: String?, p1: String?, p2: Int) {

            }
        })

        //ble扫描相关回调
        Ble.getBleApi().setOnBleScanResultCallBack(object : BleScanDeviceCallBack {
            override fun scanFinished(resultList: List<ScanResult?>?) {

            }

            override fun scanFirstDevice(result: ScanResult?) {

            }

            override fun scanDevice(result: ScanResult?) {
                Log.d(TAG, "scanDevice name = ${result?.device?.name}")
                BleDataFlow.postScanResult(result)
            }
        })
    }

    private fun initBleManager() {
        //设备UUID赋值
        val uuidMap: MutableMap<String, String> = mutableMapOf<String, String>()
        uuidMap.put(SERVICE_UUID_KEY, DEVICE_SERVICE_UUID)
        uuidMap.put(WRITE_CHARACTERRISTIC_UUID_KEY, DEVICE_WRITE_UUID)
        uuidMap.put(NOTIFY_CHARACTERRISTIC_UUID_KEY, DEVICE_NOTIFY_UUID)

        var deviceModel = mutableListOf<String>("Bowie MH1")
        var deviceUuidMap = mutableMapOf<String, MutableMap<String, String>>()
        deviceModel.forEach { model ->
            deviceUuidMap.put(model, uuidMap)
        }

        //配置扫描过滤器数据
        Ble.getBleApi().allMatchDevices = deviceModel
        //配置所有设备UUID
        Ble.getBleApi().setDeviceAllUuid(deviceUuidMap)
        //配置所有支持的设备集合
        Ble.getBleApi().allSupportDevices = deviceModel
    }

}