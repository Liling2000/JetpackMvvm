package com.module.jetpackmvvm.util

import android.content.Context
import com.tencent.mmkv.MMKV

object MMKVUtils {
    const val CRYPT_KEY = "yj_2026/01/01"

    /** 默认 MMKV 实例 */
    @JvmStatic
    private val defaultMMKV: MMKV by lazy {
        MMKV.defaultMMKV(MMKV.MULTI_PROCESS_MODE, CRYPT_KEY)
    }

    /** ===================== 初始化 ===================== */

    /**
     * 必须在 Application 中调用一次
     */
    @JvmStatic
    fun init(context: Context) {
        MMKV.initialize(context.applicationContext)
    }

    /** ===================== put ===================== */

    @JvmStatic
    fun put(key: String, value: String?) {
        defaultMMKV.encode(key, value)
    }

    @JvmStatic
    fun put(key: String, value: Int) {
        defaultMMKV.encode(key, value)
    }

    @JvmStatic
    fun put(key: String, value: Long) {
        defaultMMKV.encode(key, value)
    }

    @JvmStatic
    fun put(key: String, value: Boolean) {
        defaultMMKV.encode(key, value)
    }

    @JvmStatic
    fun put(key: String, value: Float) {
        defaultMMKV.encode(key, value)
    }

    @JvmStatic
    fun put(key: String, value: Double) {
        defaultMMKV.encode(key, value)
    }

    @JvmStatic
    fun put(key: String, value: ByteArray?) {
        defaultMMKV.encode(key, value)
    }

    /** ===================== get ===================== */

    @JvmStatic
    fun getString(key: String, def: String? = null): String? {
        return defaultMMKV.decodeString(key, def)
    }

    @JvmStatic
    fun getInt(key: String, def: Int = 0): Int {
        return defaultMMKV.decodeInt(key, def)
    }

    @JvmStatic
    fun getLong(key: String, def: Long = 0L): Long {
        return defaultMMKV.decodeLong(key, def)
    }

    @JvmStatic
    fun getBoolean(key: String, def: Boolean = false): Boolean {
        return defaultMMKV.decodeBool(key, def)
    }

    @JvmStatic
    fun getFloat(key: String, def: Float = 0f): Float {
        return defaultMMKV.decodeFloat(key, def)
    }

    @JvmStatic
    fun getDouble(key: String, def: Double = 0.0): Double {
        return defaultMMKV.decodeDouble(key, def)
    }

    @JvmStatic
    fun getBytes(key: String): ByteArray? {
        return defaultMMKV.decodeBytes(key)
    }

    /** ===================== 其他 ===================== */

    @JvmStatic
    fun remove(key: String) {
        defaultMMKV.removeValueForKey(key)
    }

    @JvmStatic
    fun clearAll() {
        defaultMMKV.clearAll()
    }

    @JvmStatic
    fun contains(key: String): Boolean {
        return defaultMMKV.containsKey(key)
    }
}
