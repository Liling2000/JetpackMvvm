package com.yj.power.activity

import android.content.Intent
import android.util.Log
import androidx.lifecycle.lifecycleScope
import com.alibaba.android.arouter.facade.annotation.Route
import com.hjq.permissions.tools.PermissionUtils
import com.module.jetpackmvvm.base.activity.BaseActivity
import com.module.jetpackmvvm.constant.RouterConstant.Companion.MobilePowerMainActivity_PAGE
import com.module.jetpackmvvm.util.PermissionManager
import com.module.jetpackmvvm.widget.NavigateTabBar
import com.yj.power.R
import com.yj.power.TestFirstFragment
import com.yj.power.databinding.ActivityMobilePowerMainBinding
import com.yj.power.service.BleDataFlow
import com.yj.power.service.BluetoothForegroundService
import com.yj.power.service.BluetoothForegroundService.Companion.ACTION_START_SCAN
import kotlinx.coroutines.launch

@Route(path = MobilePowerMainActivity_PAGE)
class MobilePowerMainActivity : BaseActivity<ActivityMobilePowerMainBinding>() {

    override fun ActivityMobilePowerMainBinding.initViewBinding() {

    }

    override fun ActivityMobilePowerMainBinding.initView() {
        initNavigationBar()
        PermissionManager.requestTest(this@MobilePowerMainActivity)
        registerBroadCastReceiver()
    }

    override fun ActivityMobilePowerMainBinding.initListener() {
        mViewBinding.toolbar.setLeftClickListener {
            finish()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK) {
            when (requestCode) {

            }
        }
    }

    /**
     * 底部导航栏初始化
     */
    private fun initNavigationBar() {
        mViewBinding.apply {
            navigationMobilePower.addTab(
                TestFirstFragment::class.java, NavigateTabBar.TabParam(
                    R.mipmap.ic_launcher,
                    R.mipmap.ic_launcher,
                    "首页",
                    false
                )
            )

            navigationMobilePower.addTab(
                TestFirstFragment::class.java, NavigateTabBar.TabParam(
                    R.mipmap.ic_launcher,
                    R.mipmap.ic_launcher,
                    "统计",
                    false
                )
            )

            navigationMobilePower.addTab(
                TestFirstFragment::class.java, NavigateTabBar.TabParam(
                    R.mipmap.ic_launcher,
                    R.mipmap.ic_launcher,
                    "设置",
                    false
                )
            )
        }
    }

    /**
     * 初始化蓝牙数据广播接收器
     */
    private fun registerBroadCastReceiver() {
        BluetoothForegroundService.startBleService(this)
    }

    override fun onDestroy() {
        super.onDestroy()
    }


}