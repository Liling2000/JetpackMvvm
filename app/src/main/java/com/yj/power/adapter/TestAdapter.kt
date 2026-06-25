package com.yj.power.adapter

import com.liling.resource.model.DeviceInfoBean
import com.module.jetpackmvvm.base.adapter.BaseAdapter
import com.yj.power.databinding.ItemTestBinding

class TestAdapter : BaseAdapter<DeviceInfoBean, ItemTestBinding>() {
    override fun ItemTestBinding.onBindViewHolder(data: DeviceInfoBean, position: Int) {
        item = data
    }

    override fun ItemTestBinding.setListener() {

    }
}