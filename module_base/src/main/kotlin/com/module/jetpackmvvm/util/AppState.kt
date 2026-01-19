package com.module.jetpackmvvm.util

import android.text.TextUtils
import android.view.View
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ProcessLifecycleOwner
import java.util.Locale

object AppState {
    val isAppForeground: Boolean
        /**
         * 判断app是否处于前端还是后台
         * @return true 前端 false 后台
         */
        get() = ProcessLifecycleOwner.get().lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)

    val isRtl: Boolean
        /**
         * 判断当前是否RTL
         * @return
         */
        get() = TextUtils.getLayoutDirectionFromLocale(Locale.getDefault()) == View.LAYOUT_DIRECTION_RTL
}
