package com.module.jetpackmvvm.util

import com.google.gson.*
import com.google.gson.reflect.TypeToken
import java.lang.reflect.Type

object GsonUtils {
    /** 全局唯一 Gson 实例 */
    @JvmStatic
    val gson: Gson by lazy {
        GsonBuilder().serializeNulls().disableHtmlEscaping().setDateFormat("yyyy-MM-dd HH:mm:ss")
            .create()
    }

    /** ===================== JSON → 对象 ===================== */

    @JvmStatic
    fun <T> fromJson(json: String?, clazz: Class<T>): T? {
        if (json.isNullOrBlank()) return null
        return runCatching {
            gson.fromJson(json, clazz)
        }.getOrNull()
    }

    @JvmStatic
    fun <T> fromJson(json: String?, type: Type): T? {
        if (json.isNullOrBlank()) return null
        return runCatching {
            gson.fromJson<T>(json, type)
        }.getOrNull()
    }

    /** JSON → List<T> */
    @JvmStatic
    inline fun <reified T> fromJsonList(json: String?): List<T>? {
        if (json.isNullOrBlank()) return null
        val type = object : TypeToken<List<T>>() {}.type
        return fromJson(json, type)
    }

    /** ===================== 对象 → JSON ===================== */

    @JvmStatic
    fun toJson(src: Any?): String {
        if (src == null) return ""
        return runCatching {
            gson.toJson(src)
        }.getOrElse { "" }
    }

    /** ===================== 安全工具 ===================== */

    @JvmStatic
    fun isJsonObject(json: String?): Boolean {
        if (json.isNullOrBlank()) return false
        return runCatching {
            JsonParser.parseString(json).isJsonObject
        }.getOrDefault(false)
    }

    @JvmStatic
    fun isJsonArray(json: String?): Boolean {
        if (json.isNullOrBlank()) return false
        return runCatching {
            JsonParser.parseString(json).isJsonArray
        }.getOrDefault(false)
    }
}
