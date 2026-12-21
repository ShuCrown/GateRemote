package com.example.gateremote.data

import android.content.Context
import com.example.gateremote.core.Channel
import com.example.gateremote.core.EventLevel
import com.example.gateremote.core.GateEvent
import org.json.JSONArray
import org.json.JSONObject

/**
 * 操作日志：本地落盘，最多保留 MAX 条。
 * 每条记录包含时间、通道、动作、结果，便于事后追溯谁在什么时候开过闸。
 */
class GateLogStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("gate_logs", Context.MODE_PRIVATE)

    fun add(event: GateEvent) {
        val all = all().toMutableList()
        all.add(0, event)
        val array = JSONArray()
        all.take(MAX).forEach { item ->
            array.put(JSONObject().apply {
                put("id", item.id)
                put("timestamp", item.timestamp)
                put("level", item.level.name)
                put("channel", item.channel.name)
                put("action", item.action)
                put("message", item.message)
            })
        }
        prefs.edit().putString(KEY_LOGS, array.toString()).apply()
    }

    fun all(): List<GateEvent> {
        val raw = prefs.getString(KEY_LOGS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).map { i ->
                val obj = array.getJSONObject(i)
                GateEvent(
                    id = obj.getLong("id"),
                    timestamp = obj.getLong("timestamp"),
                    level = runCatching { EventLevel.valueOf(obj.getString("level")) }.getOrDefault(EventLevel.INFO),
                    channel = runCatching { Channel.valueOf(obj.getString("channel")) }.getOrDefault(Channel.DEMO),
                    action = obj.getString("action"),
                    message = obj.getString("message")
                )
            }
        }.getOrDefault(emptyList())
    }

    fun clear() = prefs.edit().remove(KEY_LOGS).apply()

    companion object {
        private const val KEY_LOGS = "logs"
        private const val MAX = 100
    }
}
