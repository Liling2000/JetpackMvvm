package com.module.jetpackmvvm.util

import android.app.Activity
import com.hjq.permissions.OnPermissionCallback
import com.hjq.permissions.XXPermissions
import com.hjq.permissions.permission.PermissionLists
import com.hjq.permissions.permission.base.IPermission

class PermissionManager {
    companion object{
        fun requestTest(context: Activity){
            PermissionLists.getBluetoothScanPermission()
            XXPermissions.with(context)
                // 申请多个权限
//                .permission(PermissionLists.getAccessFineLocationPermission())
                .permission(PermissionLists.getBluetoothScanPermission())
                .permission(PermissionLists.getBluetoothConnectPermission())
                .permission(PermissionLists.getBluetoothAdvertisePermission())
                .permission(PermissionLists.getPostNotificationsPermission())
                // 设置不触发错误检测机制（局部设置）
                //.unchecked()
                .request(object : OnPermissionCallback {

                    override fun onResult(grantedList: MutableList<IPermission>, deniedList: MutableList<IPermission>) {
                        val allGranted = deniedList.isEmpty()
                        if (!allGranted) {
                            // 判断请求失败的权限是否被用户勾选了不再询问的选项
                            val doNotAskAgain = XXPermissions.isDoNotAskAgainPermissions(context, deniedList)
                            // 在这里处理权限请求失败的逻辑
                            // ......
                            return
                        }
                        // 在这里处理权限请求成功的逻辑
                        // ......
                    }
                })
        }
    }
}