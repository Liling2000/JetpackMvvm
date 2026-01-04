package com.module.jetpackmvvm.ext

import com.module.jetpackmvvm.base.application.BaseApplication
import com.module.jetpackmvvm.base.viewmodel.NetworkViewModel


/**
 * NetworkViewModel, 监听网络连接状态, 全局可使用
 */
val networkViewModel by lazy {
    BaseApplication.getInstance().getAndroidViewModel(NetworkViewModel::class.java)
}


