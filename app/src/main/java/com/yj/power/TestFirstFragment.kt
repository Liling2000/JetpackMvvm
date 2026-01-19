package com.yj.power

import android.bluetooth.le.ScanResult
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.lifecycle.lifecycleScope
import com.liling.ble.manager.Ble
import com.liling.ble.utils.BleUtils
import com.module.jetpackmvvm.base.fragment.BaseFragment
import com.yj.power.databinding.FragmentTestFirstBinding
import com.yj.power.service.BleDataFlow
import com.yj.power.service.BluetoothForegroundService
import com.yj.power.service.BluetoothForegroundService.Companion.ACTION_START_SCAN
import kotlinx.coroutines.launch

class TestFirstFragment : BaseFragment<FragmentTestFirstBinding>() {

    private val mHandler = Handler(Looper.getMainLooper())
    private var deviceInfo: ScanResult? = null
    private var sn: String? = null

    override fun FragmentTestFirstBinding.initViewBinding() {
    }

    override fun contentViewMarginTop(): Int {
        return 0
    }

    override fun FragmentTestFirstBinding.initView() {
        mToolbar?.alpha = 0.8f

    }

    override fun FragmentTestFirstBinding.initListener() {
        mViewBinding.tvConnect.setOnClickListener {
            deviceInfo?.let {
                Log.d("TestFirstFragment", "deviceInfo = ${it.device.name}, ${it.device.address}")
                Ble.getBleApi().connectWithQueue(it.device, it.device.name)
            }
        }

        mViewBinding.tvSend.setOnClickListener {
            Log.d("TestFirstFragment", "tvSend = $sn")
            sn?.let {
                val cmdStr = "BA01"
                Ble.getBleApi()
                    .writeDataWithQueue(BleUtils.stringToBytes(cmdStr), sn)
            }
        }

        mViewBinding.tvTest.setOnClickListener {
            activity?.let {
                BluetoothForegroundService.requestBleAction(it, ACTION_START_SCAN)
            }

        }


        lifecycleScope.launch {
            BleDataFlow.scanResult.collect { scanResult ->
                Log.d("TestFirstFragment", "scanResult deviceInfo = ${scanResult.device.name}, ${scanResult.device.address}")
                if (deviceInfo == null) {
                    deviceInfo = scanResult
                }
            }
        }

        lifecycleScope.launch {
            BleDataFlow.connectState.collect { deviceState ->
                Log.d("TestFirstFragment", "connectState state = ${deviceState.state}, sn = ${deviceState.device?.address}")
                sn = deviceState.device?.address
            }
        }
    }

    override fun initData(savedInstanceState: Bundle?) {
        // 测试普通对象
        mHandler.postDelayed({
            showContent()
        }, 2000)
    }

    override fun onPause() {
        super.onPause()
        mHandler.removeCallbacksAndMessages(null)
    }

    override fun onBackPressed() {
        testFragmentViewModel.setOnBackPressed1Click()
    }

    companion object {
        fun newInstance(): TestFirstFragment {
            val fragment = TestFirstFragment()
            return fragment
        }
    }
}
