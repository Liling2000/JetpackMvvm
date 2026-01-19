package com.module.jetpackmvvm.base.application

import android.app.Application
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.multidex.BuildConfig
import androidx.multidex.MultiDex
import com.alibaba.android.arouter.launcher.ARouter
import com.liling.ble.manager.Ble
import com.module.jetpackmvvm.util.MMKVUtils
import me.jessyan.autosize.AutoSize
import me.jessyan.autosize.AutoSizeConfig

/**
 * @desc：BaseApplication
 * @date：2021-04-11 17:27
 */
open class BaseApplication : Application(), ViewModelStoreOwner {

    private val mViewModelStore by lazy { ViewModelStore() }

    override fun attachBaseContext(base: Context?) {
        super.attachBaseContext(base)
        MultiDex.install(base)
    }

    override fun onCreate() {
        super.onCreate()
        sInstance = this

        initAutoSize()
        initARouter()
        Ble.getBleApi().init(this)
        MMKVUtils.init(this)
    }

    /**
     * 获取 Application 上下文的 ViewModel
     * 注意: Application 需要实现 ViewModelStoreOwner 接口.
     */
    fun <VM : ViewModel> getAndroidViewModel(modelClass: Class<VM>): VM {
        return ViewModelProvider(
            owner = this,
            factory = ViewModelProvider.AndroidViewModelFactory.getInstance(application = this)
        )[modelClass]
    }

    override val viewModelStore: ViewModelStore
        get() = mViewModelStore

    companion object {
        @Volatile
        private var sInstance: BaseApplication? = null

        @Synchronized
        fun getInstance(): BaseApplication = sInstance!!
    }

    private fun initAutoSize() {
        // 初始化AutoSize（默认已自动初始化，自定义配置时需调用）
        AutoSize.initCompatMultiProcess(this)
        // 进阶配置（可选）
        AutoSizeConfig.getInstance()
            // 是否跟随系统字体大小变化（默认true，建议保持）
            .setExcludeFontScale(true)
            // 设置适配方向：只按宽度适配（推荐）
            .setBaseOnWidth(true)
            // 忽略某些不希望适配的页面（比如WebView页面）
//          .addIgnoreActivity(MainActivity::class.java)
    }

    private fun initARouter(){
        if (BuildConfig.DEBUG) {
            ARouter.openLog()
            ARouter.openDebug()
        }
        ARouter.init(this)
    }
}