package com.yj.power.fragment

import android.content.Intent
import android.util.Log
import com.alibaba.android.arouter.launcher.ARouter
import com.module.jetpackmvvm.base.fragment.BaseFragment
import com.module.jetpackmvvm.constant.RouterConstant.Companion.MobilePowerMainActivity_PAGE
import com.module.jetpackmvvm.util.AppState
import com.yj.power.activity.MobilePowerMainActivity
import com.yj.power.databinding.FragmentHomeBinding

class HomeFragment : BaseFragment<FragmentHomeBinding>() {
    override fun FragmentHomeBinding.initViewBinding() {

    }

    override fun FragmentHomeBinding.initListener() {
        ARouter.getInstance().inject(this)
        mViewBinding.tvJump.setOnClickListener {
            ARouter.getInstance().build(MobilePowerMainActivity_PAGE).navigation()
        }
    }
}