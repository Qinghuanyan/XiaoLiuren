package com.xiaoliuren.app.data

import android.content.Context
import com.xiaoliuren.app.core.ZishiPolicy
import org.json.JSONArray
import org.json.JSONObject

/** 本地存储：历史记录与设置（SharedPreferences，纯离线） */
object Prefs {

    private const val FILE = "xiaoliuren_store"
    private const val KEY_HISTORY = "history"
    private const val KEY_ZISHI = "zishi_policy"
    private const val MAX_HISTORY = 200

    private fun sp(context: Context) = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun history(context: Context): List<Record> {
        val raw = sp(context).getString(KEY_HISTORY, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                Record(
                    id = o.optLong("id"),
                    timestamp = o.optLong("ts"),
                    mode = o.optString("mode"),
                    note = o.optString("note"),
                    monthIndex = o.optInt("m"),
                    dayIndex = o.optInt("d"),
                    hourIndex = o.optInt("h"),
                    topic = o.optString("topic", "综合"),
                )
            }
        }.getOrDefault(emptyList())
    }

    fun add(context: Context, record: Record) {
        val list = ArrayList(history(context))
        list.add(0, record)
        val trimmed = if (list.size > MAX_HISTORY) list.subList(0, MAX_HISTORY) else list
        val arr = JSONArray()
        trimmed.forEach { r ->
            arr.put(
                JSONObject()
                    .put("id", r.id)
                    .put("ts", r.timestamp)
                    .put("mode", r.mode)
                    .put("note", r.note)
                    .put("m", r.monthIndex)
                    .put("d", r.dayIndex)
                    .put("h", r.hourIndex)
                    .put("topic", r.topic),
            )
        }
        sp(context).edit().putString(KEY_HISTORY, arr.toString()).apply()
    }

    fun clearHistory(context: Context) {
        sp(context).edit().remove(KEY_HISTORY).apply()
    }

    fun zishiPolicy(context: Context): ZishiPolicy {
        val v = sp(context).getString(KEY_ZISHI, null) ?: return ZishiPolicy.ZI_CHU
        return runCatching { ZishiPolicy.valueOf(v) }.getOrDefault(ZishiPolicy.ZI_CHU)
    }

    fun setZishiPolicy(context: Context, policy: ZishiPolicy) {
        sp(context).edit().putString(KEY_ZISHI, policy.name).apply()
    }
}
