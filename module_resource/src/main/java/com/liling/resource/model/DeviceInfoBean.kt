package com.liling.resource.model

import android.bluetooth.le.ScanResult
import java.io.Serializable

data class DeviceInfoBean(var model: String, var scanResult: ScanResult?) : Serializable
