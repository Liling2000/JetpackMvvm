package com.module.jetpackmvvm.base.model

import android.text.TextUtils

data class NavigateIconBean(
    val selectedIcon: String, val unSelectedIcon: String, val iconType: Long, val isShow: Boolean
) {

    fun isSelectedIconUrlNotEmpty(): Boolean {
        return !TextUtils.isEmpty(selectedIcon)
    }

    fun isUnSelectedIconUrlNotEmpty(): Boolean {
        return !TextUtils.isEmpty(unSelectedIcon)
    }

    /**
     * icon是不是图片
     */
    fun iconIsPic(): Boolean {
        return iconType == 0L
    }

    /**
     * icon是不是Gif
     */
    fun iconIsGif(): Boolean {
        return iconType == 1L
    }
}