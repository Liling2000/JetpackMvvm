package com.yj.power.activity

import android.content.Intent
import android.util.Log
import androidx.lifecycle.lifecycleScope
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.hjq.permissions.tools.PermissionUtils
import com.module.jetpackmvvm.base.activity.BaseActivity
import com.module.jetpackmvvm.constant.RouterConstant.Companion.MainPageActivity_PAGE
import com.module.jetpackmvvm.util.PermissionManager
import com.module.jetpackmvvm.widget.NavigateTabBar
import com.yj.power.R
import com.yj.power.TestFirstFragment
import com.yj.power.databinding.ActivityMainPageBinding
import com.yj.power.databinding.ActivityMobilePowerMainBinding
import com.yj.power.fragment.HomeFragment
import com.yj.power.fragment.SettingFragment
import com.yj.power.service.BleDataFlow
import com.yj.power.service.BluetoothForegroundService
import com.yj.power.service.BluetoothForegroundService.Companion.ACTION_START_SCAN
import kotlinx.coroutines.launch

@Route(path = MainPageActivity_PAGE)
class MainPageActivity : BaseActivity<ActivityMainPageBinding>() {

    override fun ActivityMainPageBinding.initViewBinding() {

    }

    override fun ActivityMainPageBinding.initView() {
        ARouter.getInstance().inject(this)
        initNavigationBar()
    }

    override fun ActivityMainPageBinding.initListener() {

        mViewBinding.navigationBar.setTabSelectListener(object :
            NavigateTabBar.OnTabSelectedListener {
            override fun onTabSelected(holder: NavigateTabBar.ViewHolder?) {
                mViewBinding.navigationBar.showFragment(holder)
            }
        })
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
            navigationBar.addTab(
                HomeFragment::class.java, NavigateTabBar.TabParam(
                    R.mipmap.ic_launcher, R.mipmap.ic_launcher, "首页", true
                )
            )

            navigationBar.addTab(
                SettingFragment::class.java, NavigateTabBar.TabParam(
                    R.mipmap.ic_launcher, R.mipmap.ic_launcher, "设置", true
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